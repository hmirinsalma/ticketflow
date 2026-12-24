package com.ticketflow.eventservice;

import com.ticketflow.eventservice.entities.Event;
import com.ticketflow.eventservice.repos.EventRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final EventRepository repository;

    public DataLoader(EventRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        Event e1 = new Event("Concert Jazz Casablanca", "Casablanca", "MUSIC",
                LocalDateTime.now().plusDays(30), new BigDecimal("180.00"), 200, true);
        e1.setDescription("Une soirée exceptionnelle réunissant les meilleurs artistes jazz du Maroc et d'Europe.");

        Event e2 = new Event("Match de Gala - Rabat", "Rabat", "SPORT",
                LocalDateTime.now().plusDays(45), new BigDecimal("120.00"), 500, true);
        e2.setDescription("Rencontre amicale internationale au complexe sportif de Rabat.");

        Event e3 = new Event("Festival des Arts & Lumières", "Marrakech", "FESTIVAL",
                LocalDateTime.now().plusDays(20), new BigDecimal("250.00"), 400, true);
        e3.setDescription("Trois jours de spectacles vivants, concerts en plein air et installations artistiques.");

        Event e4 = new Event("Conférence Cloud & IA 2026", "Casablanca", "CONFERENCE",
                LocalDateTime.now().plusDays(15), new BigDecimal("350.00"), 150, true);
        e4.setDescription("Architecture microservices, Spring Cloud, IA générative et retour d'expérience terrain.");

        Event e5 = new Event("Pièce Classique au Théâtre", "Tanger", "THEATRE",
                LocalDateTime.now().plusDays(35), new BigDecimal("95.00"), 120, true);
        e5.setDescription("Représentation contemporaine portée par une troupe nationale primée.");

        Event e6 = new Event("Avant-première Cinéma", "Fès", "CINEMA",
                LocalDateTime.now().plusDays(10), new BigDecimal("70.00"), 100, true);
        e6.setDescription("Projection exclusive suivie d'un échange avec l'équipe du film.");

        Event draft = new Event("Brouillon privé - Gala 2027", "Marrakech", "THEATRE",
                LocalDateTime.now().plusDays(90), new BigDecimal("150.00"), 80, false);
        draft.setDescription("Événement en préparation, non visible dans le catalogue public.");

        repository.save(e1);
        repository.save(e2);
        repository.save(e3);
        repository.save(e4);
        repository.save(e5);
        repository.save(e6);
        repository.save(draft);
    }
}
