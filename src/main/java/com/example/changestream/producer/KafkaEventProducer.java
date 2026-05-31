package com.example.changestream.producer;

import com.example.changestream.model.ChangeEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventProducer {

    private final KafkaTemplate<String, ChangeEvent> kafkaTemplate;

    @Value("${app.kafka.topic}")
    private String topic;

    public void publish(ChangeEvent event) {
        CompletableFuture<SendResult<String, ChangeEvent>> future = kafkaTemplate.send(topic, event.getDocumentId(), event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish event key={} event={}", event.getDocumentId(), event, ex);
            } else {
                RecordMetadata meta = result.getRecordMetadata();
                log.info("Published event to topic={} partition={} offset={} key={} event={}",
                        meta.topic(), meta.partition(), meta.offset(), event.getDocumentId(), event);
            }
        });
    }
}
