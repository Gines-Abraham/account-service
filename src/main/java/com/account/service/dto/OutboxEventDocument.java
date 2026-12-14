package com.account.service.dto;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "outbox_events")
public record OutboxEventDocument(

        @Id
        String id,
        String aggregateId,
        String eventType,
        String payload,
        String status,
        LocalDateTime createdAt

) {
}
