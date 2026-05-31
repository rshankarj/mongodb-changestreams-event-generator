package com.example.changestream.service;

import com.example.changestream.model.ChangeEvent;
import com.example.changestream.producer.KafkaEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@EnableRetry
@RequiredArgsConstructor
public class EventGeneratorService {

    private final KafkaEventProducer producer;

    @Retryable(maxAttempts = 3)
    public void generate(ChangeEvent event) {

        log.info("Generating Event : {}", event);

        producer.publish(event);
    }
}