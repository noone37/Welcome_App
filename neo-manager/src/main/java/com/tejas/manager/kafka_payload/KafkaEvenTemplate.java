package com.tejas.manager.kafka_payload;

import java.util.Map;
import java.util.UUID;
import java.time.Instant;

import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;


@Data
public class KafkaEvenTemplate {
    private String eventId;
    private String eventType;
    private String timestamp;
    private Map<String, Object> payload;
    
    public KafkaEvenTemplate(String eventType, Map<String, Object> payload) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.payload = payload;
        this.timestamp = Instant.now().toString();
    }

    @Autowired
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static Map<String, Object> convertToMap(Object obj) {
        return objectMapper.convertValue(obj, new TypeReference<Map<String, Object>>() {});
    }

}
