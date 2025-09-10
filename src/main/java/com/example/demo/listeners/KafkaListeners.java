package com.example.demo.listeners;


import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaListeners {

    @KafkaListener(
            topics = "mail",
            groupId = "groupId"
    )
    public void onMessage(String message) {
        System.out.println("Listener received: " + message);
    }
}
