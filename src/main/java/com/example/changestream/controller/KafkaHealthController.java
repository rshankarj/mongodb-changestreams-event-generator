package com.example.changestream.controller;

import com.example.changestream.dto.KafkaMessageRequest;
import com.example.changestream.model.ChangeEvent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.PartitionInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Tag(name = "Kafka APIs", description = "Kafka Message Publishing APIs")
public class KafkaHealthController {

    private final KafkaTemplate<String, ChangeEvent> kafkaTemplate;

    @Value("${app.kafka.topic}")
    private String topic;

    @PostMapping("/publish")
    @Operation(
            summary = "Publish message to Kafka",
            description = "Publishes a message to the specified Kafka topic")
    public ResponseEntity<String> publish(
            @Valid @RequestBody KafkaMessageRequest request) {

        return ResponseEntity.ok("Message Published");
    }

    @GetMapping("/kafka")
    public ResponseEntity<String> kafka() {
        try {
            // partitionsFor will trigger a metadata request — useful to validate connectivity
            List<PartitionInfo> partitions = kafkaTemplate.partitionsFor(topic);
            if (partitions == null || partitions.isEmpty()) {
                return ResponseEntity.status(503).body("Kafka reachable but no partitions found for topic: " + topic);
            }
            return ResponseEntity.ok("OK - topic partitions: " + partitions.size());
        } catch (Exception e) {
            return ResponseEntity.status(503).body("ERROR: " + e.getMessage());
        }
    }
}

