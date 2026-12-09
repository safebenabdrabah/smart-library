package com.library.notification_service.listener;

import com.library.notification_service.DTOs.LoanEvent;
import com.library.notification_service.config.RabbitMQConfig;
import com.library.notification_service.services.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class LoanEventListener {

    private final NotificationService notificationService;

    public LoanEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void onLoanEvent(LoanEvent event) {
        System.out.println("Event received: " + event.type()
                + " for " + event.username() + " (" + event.bookTitle() + ")");
        notificationService.process(event).subscribe();
    }
}
