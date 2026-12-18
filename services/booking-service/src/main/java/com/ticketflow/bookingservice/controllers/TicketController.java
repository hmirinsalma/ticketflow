package com.ticketflow.bookingservice.controllers;

import com.ticketflow.bookingservice.client.EventClient;
import com.ticketflow.bookingservice.dto.EventResponse;
import com.ticketflow.bookingservice.entities.Booking;
import com.ticketflow.bookingservice.repos.BookingRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeFormatter;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api/v1/tickets")
public class TicketController {

    private final BookingRepository bookingRepository;
    private final EventClient eventClient;

    public TicketController(BookingRepository bookingRepository, EventClient eventClient) {
        this.bookingRepository = bookingRepository;
        this.eventClient = eventClient;
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<String> downloadTicket(@PathVariable Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));

        if (booking.getStatus() != Booking.BookingStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking is not confirmed yet");
        }

        // Récupérer les informations de l'événement
        EventResponse event = eventClient.getById(booking.getEventId());

        // Générer le HTML du ticket
        String ticketHtml = generateTicketHtml(booking, event);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_HTML);
        headers.setContentDispositionFormData("attachment", "ticket-" + bookingId + ".html");

        return ResponseEntity.ok()
                .headers(headers)
                .body(ticketHtml);
    }

    private String generateTicketHtml(Booking booking, EventResponse event) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        return """
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Ticket - %s</title>
    <style>
        body {
            font-family: 'Arial', sans-serif;
            background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
            margin: 0;
            padding: 20px;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }
        .ticket {
            background: white;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
            max-width: 600px;
            overflow: hidden;
        }
        .ticket-header {
            background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
            color: white;
            padding: 30px;
            text-align: center;
        }
        .ticket-header h1 {
            margin: 0 0 10px 0;
            font-size: 28px;
        }
        .ticket-header .ticket-number {
            font-size: 14px;
            opacity: 0.9;
        }
        .ticket-body {
            padding: 30px;
        }
        .info-row {
            display: flex;
            justify-content: space-between;
            padding: 15px 0;
            border-bottom: 1px solid #eee;
        }
        .info-row:last-child {
            border-bottom: none;
        }
        .info-label {
            font-weight: bold;
            color: #666;
        }
        .info-value {
            color: #333;
            text-align: right;
        }
        .qr-code {
            text-align: center;
            padding: 20px;
            background: #f8f9fa;
            margin: 20px 0;
            border-radius: 10px;
        }
        .footer {
            text-align: center;
            padding: 20px;
            background: #f8f9fa;
            font-size: 12px;
            color: #666;
        }
        @media print {
            body {
                background: white;
            }
        }
    </style>
</head>
<body>
    <div class="ticket">
        <div class="ticket-header">
            <h1>🎫 TicketFlow</h1>
            <div class="ticket-number">Billet N° #%d</div>
        </div>
        <div class="ticket-body">
            <div class="info-row">
                <span class="info-label">📅 Événement</span>
                <span class="info-value">%s</span>
            </div>
            <div class="info-row">
                <span class="info-label">📍 Lieu</span>
                <span class="info-value">%s</span>
            </div>
            <div class="info-row">
                <span class="info-label">🕒 Date & Heure</span>
                <span class="info-value">%s</span>
            </div>
            <div class="info-row">
                <span class="info-label">🎟️ Nombre de places</span>
                <span class="info-value">%d</span>
            </div>
            <div class="info-row">
                <span class="info-label">💰 Prix total</span>
                <span class="info-value">%s MAD</span>
            </div>
            <div class="info-row">
                <span class="info-label">📋 Catégorie</span>
                <span class="info-value">%s</span>
            </div>
            <div class="qr-code">
                <div style="font-size: 48px;">📱</div>
                <div style="margin-top: 10px; color: #666;">CODE: TICKET-%d</div>
            </div>
        </div>
        <div class="footer">
            ⚠️ Présentez ce billet à l'entrée de l'événement<br>
            Pour toute question, contactez: support@ticketflow.ma
        </div>
    </div>
</body>
</html>
                """.formatted(
                event.title(),
                booking.getId(),
                event.title(),
                event.city(),
                event.startAt() != null ? event.startAt().format(formatter) : "Date à définir",
                booking.getQuantity(),
                booking.getTotalPrice(),
                event.category(),
                booking.getId()
        );
    }
}
