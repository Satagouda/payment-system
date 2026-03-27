package com.community.paymentservice;

import org.springframework.stereotype.Service;

@Service
public class KafkaProducer {

    public void send(String message) {
        System.out.println("Kafka Event: " + message);
    }
}