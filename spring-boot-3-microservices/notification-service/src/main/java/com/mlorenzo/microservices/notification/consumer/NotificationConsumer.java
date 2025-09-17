package com.mlorenzo.microservices.notification.consumer;

import com.mlorenzo.microservices.order.event.OrderPlacedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationConsumer {
    private final JavaMailSender javaMailSender;
    private final String topicName;

    public NotificationConsumer(@Value("kafka.topic") String topicName, JavaMailSender javaMailSender) {
        this.topicName = topicName;
        this.javaMailSender = javaMailSender;
    }

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(OrderPlacedEvent orderPlacedEvent) {
        log.info("Got message from Kafka Topic {}", topicName);
        sendEmail(orderPlacedEvent);
    }

    private void sendEmail(OrderPlacedEvent orderPlacedEvent) {
        MimeMessagePreparator messagePreparator = mimeMessage -> {
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage);
            messageHelper.setFrom("springshop@email.com");
            messageHelper.setTo(orderPlacedEvent.getCustomerEmail().toString());
            messageHelper.setSubject(String
                    .format("Your Order with Order Number %s is placed successfully", orderPlacedEvent.getOrderNumber()));
            messageHelper.setText(String.format("""
                    Hi %s %s.
                    
                    Your Order with Order Number %s is placed successfully.
                    
                    Best Regards.
                    SprinorderPlacedEventg Shop.
                    """, orderPlacedEvent.getCustomerFirstName(), orderPlacedEvent.getCustomerLastName(),
                    orderPlacedEvent.getOrderNumber()));
        };

        try {
            javaMailSender.send(messagePreparator);
            log.info("Order notification email sent!!");
        }
        catch (MailException e) {
            log.error("Exception occurred when sending email", e);
            throw new RuntimeException("Exception occurred when sending email to springshop@email.com", e);
        }
    }
}
