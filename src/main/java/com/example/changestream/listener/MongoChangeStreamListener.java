package com.example.changestream.listener;

import com.example.changestream.model.ChangeEvent;
import com.example.changestream.service.EventGeneratorService;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.changestream.ChangeStreamDocument;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.BsonDocument;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class MongoChangeStreamListener {

    private final MongoTemplate mongoTemplate;

    private final EventGeneratorService eventGeneratorService;

    @PostConstruct
    public void startListener() {

        new Thread(() -> {

            MongoDatabase database = mongoTemplate.getDb();

            MongoCollection<Document> collection =
                    database.getCollection("policy");

            collection.watch().forEach(this::processChange);

        }).start();
    }

    private void processChange(ChangeStreamDocument<Document> change) {

        try {

            String documentId = null;

//            Document documentKey = change.getDocumentKey();

            BsonDocument documentKey = change.getDocumentKey();


            if (documentKey != null && documentKey.containsKey("_id")) {

                documentId = documentKey.get("_id").toString();
            }

            ChangeEvent event = ChangeEvent.builder()
                    .documentId(documentId)
                    .operationType(change.getOperationType().getValue())
                    .fullDocument(change.getFullDocument())
                    .eventTime(Instant.now())
                    .build();

            log.info("Received MongoDB Change Event : {}", event);

            eventGeneratorService.generate(event);

        } catch (Exception ex) {

            log.error("Error processing change stream", ex);
        }
    }
}