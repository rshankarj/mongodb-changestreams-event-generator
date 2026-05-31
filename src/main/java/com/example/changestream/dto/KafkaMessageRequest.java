package com.example.changestream.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KafkaMessageRequest {

    @NotBlank
    private String topic;

    @NotBlank
    private String message;
}
