package com.library.notification_service.services;

import com.library.notification_service.DTOs.LoanEvent;
import com.library.notification_service.entities.Notification;
import com.library.notification_service.repositories.NotificationRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

@Service
public class NotificationService {

    private final NotificationRepository repository;

    // pushes each new notification to everyone connected to the SSE stream
    private final Sinks.Many<Notification> sink = Sinks.many().multicast().directBestEffort();


    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    public Mono<Notification> process(LoanEvent event) {
        Notification notification = new Notification(
                event.username(), buildMessage(event), event.type());

        return repository.save(notification)
                .doOnNext(sink::tryEmitNext);
    }

    public Flux<Notification> findAll() {
        return repository.findAll();
    }

    public Flux<Notification> findByUsername(String username) {
        return repository.findByUsername(username);
    }

    public Flux<Notification> stream(String username) {
        return sink.asFlux()
                .filter(notification ->
                        notification.getUsername().equals(username));
    }

    private String buildMessage(LoanEvent event) {
        return switch (event.type()) {
            case "LOAN_CREATED" -> "Vous avez emprunté « " + event.bookTitle()
                    + " ». Retour avant le " + event.dueDate() + ".";
            case "LOAN_RETURNED" -> "Vous avez retourné « " + event.bookTitle() + " ». Merci !";
            case "LOAN_OVERDUE" -> "Le livre « " + event.bookTitle()
                    + " » est en retard (date limite : " + event.dueDate() + ").";
            default -> "Mise à jour de votre emprunt de « " + event.bookTitle() + " ».";
        };
    }
}
