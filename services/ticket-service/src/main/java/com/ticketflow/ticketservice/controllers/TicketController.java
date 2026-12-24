package com.ticketflow.ticketservice.controllers;

import com.ticketflow.ticketservice.dto.TicketRequest;
import com.ticketflow.ticketservice.dto.TicketResponse;
import com.ticketflow.ticketservice.entities.Ticket;
import com.ticketflow.ticketservice.entities.TicketStatus;
import com.ticketflow.ticketservice.services.TicketService;
import jakarta.validation.Valid;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> generateTicket(@Valid @RequestBody TicketRequest request) {
        Ticket ticket = ticketService.generateTicket(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new TicketResponse(ticket));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicketById(@PathVariable Long id) {
        return ResponseEntity.ok(new TicketResponse(ticketService.getTicketById(id)));
    }

    @GetMapping("/code/{ticketCode}")
    public ResponseEntity<TicketResponse> getTicketByCode(@PathVariable String ticketCode) {
        return ResponseEntity.ok(new TicketResponse(ticketService.getTicketByCode(ticketCode)));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<TicketResponse>> getTicketsByBookingId(@PathVariable Long bookingId) {
        List<TicketResponse> response = ticketService.getTicketsByBookingId(bookingId).stream()
                .map(TicketResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<TicketResponse>> getTicketsByCustomerId(@PathVariable Long customerId) {
        List<TicketResponse> response = ticketService.getTicketsByCustomerId(customerId).stream()
                .map(TicketResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/download/{ticketCode}")
    public ResponseEntity<String> downloadTicketByCode(@PathVariable String ticketCode) {
        Ticket ticket = ticketService.getTicketByCode(ticketCode);
        String html = buildPrintableTicketHtml(ticket);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_HTML);
        headers.setContentDispositionFormData("attachment", "ticket-" + ticket.getTicketCode() + ".html");
        return ResponseEntity.ok().headers(headers).body(html);
    }

    @GetMapping("/booking/{bookingId}/download")
    public ResponseEntity<String> downloadByBooking(@PathVariable Long bookingId) {
        List<Ticket> tickets = ticketService.getTicketsByBookingId(bookingId);
        if (tickets.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        String html = buildPrintableTicketHtml(tickets.get(0));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_HTML);
        headers.setContentDispositionFormData("attachment", "ticket-booking-" + bookingId + ".html");
        return ResponseEntity.ok().headers(headers).body(html);
    }

    @PostMapping("/scan/{ticketCode}")
    public ResponseEntity<TicketResponse> scanTicket(@PathVariable String ticketCode) {
        return ResponseEntity.ok(new TicketResponse(ticketService.scanTicket(ticketCode)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<TicketResponse> cancelTicket(@PathVariable Long id) {
        return ResponseEntity.ok(new TicketResponse(ticketService.cancelTicket(id)));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TicketResponse>> getTicketsByStatus(@PathVariable TicketStatus status) {
        List<TicketResponse> response = ticketService.getTicketsByStatus(status).stream()
                .map(TicketResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    private String buildPrintableTicketHtml(Ticket ticket) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String issued = ticket.getIssuedAt() != null ? ticket.getIssuedAt().format(fmt) : "";
        String seat = ticket.getSeatNumber() != null ? ticket.getSeatNumber() : "Libre";
        return """
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <title>Billet TicketFlow - %s</title>
  <style>
    body { font-family: 'Segoe UI', sans-serif; background: #0f172a; display: flex; justify-content: center; padding: 40px 16px; margin: 0; }
    .ticket { background: #fff; border-radius: 20px; max-width: 560px; width: 100%%; overflow: hidden; box-shadow: 0 24px 60px rgba(0,0,0,.35); }
    .header { background: linear-gradient(135deg, #4f46e5, #0ea5e9); color: #fff; padding: 28px 32px; }
    .header h1 { margin: 0; font-size: 26px; }
    .code { font-family: monospace; font-size: 18px; letter-spacing: 2px; background: rgba(255,255,255,.18); padding: 8px 14px; border-radius: 10px; display: inline-block; margin-top: 12px; }
    .body { padding: 28px 32px; }
    .row { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px dashed #e2e8f0; }
    .label { color: #64748b; font-size: 13px; text-transform: uppercase; letter-spacing: .05em; }
    .value { color: #0f172a; font-weight: 600; }
    .badge { background: #dcfce7; color: #166534; padding: 4px 12px; border-radius: 999px; font-size: 12px; }
    .footer { background: #f8fafc; padding: 18px 32px; font-size: 12px; color: #64748b; text-align: center; }
    @media print { body { background: #fff; padding: 0; } .ticket { box-shadow: none; border: 1px solid #cbd5e1; } }
  </style>
</head>
<body>
  <div class="ticket">
    <div class="header">
      <h1>TicketFlow — Billet Électronique</h1>
      <div class="code">%s</div>
    </div>
    <div class="body">
      <div class="row"><span class="label">Réservation</span><span class="value">#%d</span></div>
      <div class="row"><span class="label">Événement</span><span class="value">#%d</span></div>
      <div class="row"><span class="label">Place</span><span class="value">%s</span></div>
      <div class="row"><span class="label">Émis le</span><span class="value">%s</span></div>
      <div class="row"><span class="label">Statut</span><span class="value"><span class="badge">%s</span></span></div>
    </div>
    <div class="footer">Présentez ce code unique à l'entrée. Aucune donnée personnelle n'est exposée dans ce code.</div>
  </div>
</body>
</html>
""".formatted(ticket.getTicketCode(), ticket.getTicketCode(), ticket.getBookingId(),
                ticket.getEventId(), seat, issued, ticket.getStatus().name());
    }
}
