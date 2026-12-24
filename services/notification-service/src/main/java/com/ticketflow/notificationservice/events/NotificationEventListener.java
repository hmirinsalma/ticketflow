package com.ticketflow.notificationservice.events;

import com.ticketflow.notificationservice.entities.NotificationChannel;
import com.ticketflow.notificationservice.services.NotificationService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "ticketflow.kafka.enabled", havingValue = "true")
public class NotificationEventListener {

    private final NotificationService notificationService;

    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "booking-created", groupId = "notification-group")
    public void handleBookingCreated(BookingEvent event) {
        String subject = "Confirmation de réservation - " + event.getEventName();
        String content = String.format(
            "Bonjour,\n\nVotre réservation #%d a été créée avec succès.\n\n" +
            "Événement: %s\n" +
            "Quantité: %d billets\n" +
            "Total: %.2f MAD\n\n" +
            "Merci de procéder au paiement pour confirmer votre réservation.\n\n" +
            "Cordialement,\nL'équipe TicketFlow",
            event.getBookingId(), event.getEventName(), event.getQuantity(), event.getTotalPrice()
        );
        notificationService.sendNotification(
            event.getCustomerId(), event.getCustomerEmail(),
            NotificationChannel.EMAIL, "BOOKING_CREATED", subject, content
        );
    }

    @KafkaListener(topics = "payment-succeeded", groupId = "notification-group")
    public void handlePaymentSucceeded(PaymentEvent event) {
        String subject = "Paiement confirmé - Réservation #" + event.getBookingId();
        String content = String.format(
            "Bonjour,\n\nVotre paiement de %.2f %s a été confirmé.\n\n" +
            "Référence de paiement: #%d\n" +
            "Méthode: %s\n\n" +
            "Vos billets seront générés sous peu.\n\n" +
            "Cordialement,\nL'équipe TicketFlow",
            event.getAmount(), event.getCurrency(), event.getPaymentId(), event.getPaymentMethod()
        );
        notificationService.sendNotification(
            event.getCustomerId(), event.getCustomerEmail(),
            NotificationChannel.EMAIL, "PAYMENT_SUCCEEDED", subject, content
        );
    }

    @KafkaListener(topics = "payment-failed", groupId = "notification-group")
    public void handlePaymentFailed(PaymentEvent event) {
        String subject = "Échec de paiement - Réservation #" + event.getBookingId();
        String content = String.format(
            "Bonjour,\n\nNous n'avons pas pu traiter votre paiement de %.2f %s.\n\n" +
            "Veuillez vérifier vos informations de paiement et réessayer.\n\n" +
            "Cordialement,\nL'équipe TicketFlow",
            event.getAmount(), event.getCurrency()
        );
        notificationService.sendNotification(
            event.getCustomerId(), event.getCustomerEmail(),
            NotificationChannel.EMAIL, "PAYMENT_FAILED", subject, content
        );
    }

    @KafkaListener(topics = "ticket-issued", groupId = "notification-group")
    public void handleTicketIssued(TicketEvent event) {
        String subject = "Votre billet est prêt - " + event.getEventName();
        String content = String.format(
            "Bonjour,\n\nVotre billet a été généré avec succès!\n\n" +
            "Code du billet: %s\n" +
            "Événement: %s\n" +
            "QR Code: %s\n\n" +
            "Présentez ce code à l'entrée de l'événement.\n\n" +
            "Cordialement,\nL'équipe TicketFlow",
            event.getTicketCode(), event.getEventName(), event.getQrCodeUrl()
        );
        notificationService.sendNotification(
            event.getCustomerId(), event.getCustomerEmail(),
            NotificationChannel.EMAIL, "TICKET_ISSUED", subject, content
        );
    }
}
