package com.library.notification_service.repositories;

import com.library.notification_service.entities.Notification;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class NotificationRepository {
    private final List<Notification> notifications = new CopyOnWriteArrayList<>();
    private final AtomicLong sequence = new AtomicLong(1);

    public Mono<Notification> save(Notification notification) {
        notification.setId(sequence.getAndIncrement());
        notifications.add(notification);
        return Mono.just(notification);
    }

    public Flux<Notification> findAll() {
        return Flux.fromIterable(notifications);
    }

    public Flux<Notification> findByUsername(String username) {
        return Flux.fromIterable(notifications)
                .filter(n -> n.getUsername().equals(username));
    }
}
