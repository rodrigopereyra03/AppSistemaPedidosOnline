package com.example.service.impl;

import com.example.events.OrderCancelledEvent;
import com.example.events.OrderConfirmedEvent;
import com.example.service.INotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements INotificationService {

    @Override
    public void sendOrderConfirmedNotification(OrderConfirmedEvent event) {
        log.info("📧 Sending order confirmation notification for order: {} to user: {}", 
                event.getOrderId(), event.getUserId());
        
        String emailSubject = "Order Confirmed - Order #" + event.getOrderId();
        String emailBody = String.format(
            "Dear Customer,\n\n" +
            "Your order #%d has been confirmed and is being processed.\n\n" +
            "Thank you for your purchase!\n\n" +
            "Best regards,\n" +
            "E-commerce Team",
            event.getOrderId()
        );
        
        log.info("Email subject: {}", emailSubject);
        log.info("Email body: {}", emailBody);
    }

    @Override
    public void sendOrderCancelledNotification(OrderCancelledEvent event) {
        log.info("📧 Sending order cancellation notification for order: {} to user: {}", 
                event.getOrderId(), event.getUserId());
        
        String emailSubject = "Order Cancelled - Order #" + event.getOrderId();
        String emailBody = String.format(
            "Dear Customer,\n\n" +
            "We regret to inform you that your order #%d has been cancelled.\n\n" +
            "Reason: %s\n\n" +
            "If you have any questions, please contact our support team.\n\n" +
            "Best regards,\n" +
            "E-commerce Team",
            event.getOrderId(),
            event.getReason()
        );
        
        log.info("Email subject: {}", emailSubject);
        log.info("Email body: {}", emailBody);

    }
}


