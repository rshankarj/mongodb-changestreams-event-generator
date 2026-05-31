package com.example.changestream.service;

import com.example.changestream.model.ChangeEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, ChangeEvent> kafkaTemplate;

    public void publish(String topic, ChangeEvent message) {
        kafkaTemplate.send(topic, message);
    }
}
