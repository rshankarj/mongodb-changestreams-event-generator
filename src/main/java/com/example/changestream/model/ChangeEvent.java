package com.example.changestream.model;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ChangeEvent {

    private String operationType;
    private String documentId;
    private Object fullDocument;
    private Instant eventTime;
}