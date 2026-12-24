package com.ticketflow.paymentservice.services;

import com.ticketflow.paymentservice.clients.BookingClient;
import com.ticketflow.paymentservice.clients.StripeClient;
import com.ticketflow.paymentservice.clients.TicketClient;
import com.ticketflow.paymentservice.dto.PaymentRequest;
import com.ticketflow.paymentservice.entities.Payment;
import com.ticketflow.paymentservice.entities.PaymentStatus;
import com.ticketflow.paymentservice.entities.Transaction;
import com.ticketflow.paymentservice.exceptions.PaymentNotFoundException;
import com.ticketflow.paymentservice.repositories.PaymentRepository;
import com.ticketflow.paymentservice.repositories.TransactionRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final TransactionRepository transactionRepository;
    private final StripeClient stripeClient;
    private final BookingClient bookingClient;
    private final TicketClient ticketClient;

    @Value("${payment.simulation.enabled:true}")
    private boolean simulationEnabled;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            TransactionRepository transactionRepository,
            StripeClient stripeClient,
            BookingClient bookingClient,
            TicketClient ticketClient) {
        this.paymentRepository = paymentRepository;
        this.transactionRepository = transactionRepository;
        this.stripeClient = stripeClient;
        this.bookingClient = bookingClient;
        this.ticketClient = ticketClient;
    }

    @Override
    @Transactional
    public Payment createPayment(PaymentRequest request) {
        logger.info("Creating payment for booking: {}", request.getBookingId());

        String paymentIntentId = stripeClient.createPaymentIntent(
                request.getAmount(),
                request.getCurrency()
        );

        Payment payment = new Payment();
        payment.setBookingId(request.getBookingId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency().toUpperCase());
        payment.setMethod(request.getMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setTransactionId(paymentIntentId);

        payment = paymentRepository.save(payment);
        createTransaction(payment.getId(), "CREATED", "Payment created");
        return payment;
    }

    @Override
    @Transactional
    public Payment completePayment(Long paymentId) {
        Payment payment = getPaymentById(paymentId);

        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            return payment; // Idempotent
        }
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Payment is not in PENDING status (current: " + payment.getStatus() + ")");
        }

        payment.setStatus(PaymentStatus.COMPLETED);
        payment = paymentRepository.save(payment);
        createTransaction(payment.getId(), "COMPLETED", "Payment completed successfully");

        confirmAndIssueTickets(payment.getBookingId());
        return payment;
    }

    @Override
    @Transactional
    public Payment simulatePayment(Long paymentId, String outcome) {
        if (!simulationEnabled) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Payment simulation is disabled in this environment");
        }
        Payment payment = getPaymentById(paymentId);
        String normalized = outcome == null ? "SUCCESS" : outcome.trim().toUpperCase();

        return switch (normalized) {
            case "SUCCESS" -> completePayment(paymentId);
            case "FAILURE", "FAILED" -> {
                if (payment.getStatus() != PaymentStatus.PENDING) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment is not PENDING");
                }
                payment.setStatus(PaymentStatus.FAILED);
                payment = paymentRepository.save(payment);
                createTransaction(payment.getId(), "FAILED", "Simulated payment failure");
                yield payment;
            }
            case "CANCEL", "CANCELLED" -> {
                if (payment.getStatus() != PaymentStatus.PENDING) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment is not PENDING");
                }
                payment.setStatus(PaymentStatus.FAILED);
                payment.setMetadata("CANCELLED_BY_USER");
                payment = paymentRepository.save(payment);
                createTransaction(payment.getId(), "CANCELLED", "Simulated payment cancellation");
                yield payment;
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported simulation outcome: " + outcome + " (use SUCCESS, FAILED or CANCELLED)");
        };
    }

    @Override
    @Transactional
    public Payment refundPayment(Long paymentId) {
        Payment payment = getPaymentById(paymentId);
        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            return payment;
        }
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only COMPLETED payments can be refunded");
        }
        payment.setStatus(PaymentStatus.REFUNDED);
        payment = paymentRepository.save(payment);
        createTransaction(payment.getId(), "REFUNDED", "Payment refunded");
        return payment;
    }

    @Override
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + id));
    }

    @Override
    @Transactional
    public Payment processWebhook(String payload, String signature) {
        boolean isValid = stripeClient.verifyWebhookSignature(payload, signature);
        if (!isValid) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid webhook signature");
        }
        logger.info("Verified Stripe webhook received");
        return null;
    }

    @Override
    public List<Payment> getPaymentsByBookingId(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }

    private void confirmAndIssueTickets(Long bookingId) {
        try {
            BookingClient.BookingSummary booking = bookingClient.confirmBooking(bookingId);
            logger.info("✅ Booking {} confirmed after payment", bookingId);
            
            if (booking == null) {
                logger.error("❌ CRITICAL: confirmBooking returned null for bookingId {}", bookingId);
                // ⚠️ NE PAS catcher silencieusement - remonter l'erreur
                throw new RuntimeException("Booking confirmation failed: null response");
            }
            
            if (booking.quantity() == null || booking.quantity() <= 0) {
                logger.warn("⚠️ Booking {} has invalid quantity: {}", bookingId, booking.quantity());
                return;
            }
            
            int successCount = 0;
            int failCount = 0;
            
            for (int i = 1; i <= booking.quantity(); i++) {
                try {
                    ticketClient.generateTicket(new TicketClient.TicketIssueRequest(
                            booking.id(),
                            booking.eventId(),
                            booking.customerId(),
                            "PLACE-" + i
                    ));
                    successCount++;
                    logger.debug("✅ Ticket {}/{} generated for booking {}", i, booking.quantity(), bookingId);
                } catch (Exception te) {
                    failCount++;
                    logger.error("❌ Failed to issue ticket {}/{} for booking {}: {}", 
                            i, booking.quantity(), bookingId, te.getMessage(), te);
                }
            }
            
            logger.info("📊 Ticket generation summary for booking {}: {} success, {} failed",
                    bookingId, successCount, failCount);
            
            // ⚠️ Si TOUS les tickets échouent, c'est critique
            if (failCount > 0 && successCount == 0) {
                logger.error("🔴 CRITICAL: ALL tickets failed for booking {}! Manual intervention required.", bookingId);
                // TODO: Envoyer alerte admin, ajouter à dead letter queue
            }
            
        } catch (Exception e) {
            logger.error("🔴 CRITICAL: Failed to confirm booking {}: {}", bookingId, e.getMessage(), e);
            // ⚠️ NE PAS catcher silencieusement - remonter l'erreur pour retry/alerting
            throw new RuntimeException("Booking confirmation process failed for bookingId " + bookingId, e);
        }
    }

    private void createTransaction(Long paymentId, String type, String details) {
        Transaction transaction = new Transaction();
        transaction.setPaymentId(paymentId);
        transaction.setType(type);
        transaction.setDetails(details);
        transactionRepository.save(transaction);
    }
}
