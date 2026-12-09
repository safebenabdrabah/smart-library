package com.library.notification_service.controllers;

import com.library.notification_service.entities.Notification;
import com.library.notification_service.services.NotificationService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public Flux<Notification> getAll() {
        return notificationService.findAll();
    }

    @GetMapping("/user/{username}")
    public Flux<Notification> getByUser(@PathVariable String username) {
        return notificationService.findByUsername(username);
    }

    @GetMapping(value = "/stream/{username}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Notification> stream(@PathVariable String username) {
        return notificationService.stream(username);
    }
}
