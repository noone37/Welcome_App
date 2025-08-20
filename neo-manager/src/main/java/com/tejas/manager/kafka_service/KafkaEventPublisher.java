package com.tejas.manager.kafka_service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejas.manager.kafka_payload.KafkaEvenTemplate;

import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.CompletableFuture;


@Slf4j
@Service
public class KafkaEventPublisher {

    // @Autowired
    // private KafkaTemplate<String, Object> template;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    public KafkaTemplate<String, String> kafkaTemplate;

    public void sendEvent(String topic, String eventType, Map<String, Object> payload) {
        try {
            KafkaEvenTemplate ket = new KafkaEvenTemplate(eventType, payload);

            String jsonEvent = objectMapper.writeValueAsString(ket);
            // ProducerRecord<String, String> record = new ProducerRecord<>(topic, json);
            CompletableFuture<SendResult<String, String>> future = 
                kafkaTemplate.send(topic, jsonEvent);
            future.whenComplete((result, exception) -> {
                if (exception != null) {
                    log.error("[KAFKA-EVENT-ERROR] Failed to send event {}", exception.getMessage());
                    exception.printStackTrace();
                } else {
                    log.info("[KAFKA-EVENT-INFO] ==> {}\n{}", ket, result);
                    // log.info("[KAFKA-EVENT-INFO] {}\nSent to topic: {}\tPartition: {}\tOffset: {}",
                    //         ket, metadata.topic(), metadata.partition(), metadata.offset());
                }
            });

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

}


// // public void sendMessageToTopic(String message) {
// //     CompletableFuture<SendResult<String, Object>> future = template.send(, message);
// //     future.whenComplete((result, ex) -> {
// //         if (ex == null) {
// //             log.info("Sent message=[{}] with offset=[{}]", message, result.getRecordMetadata().offset());
// //         } else {
// //             log.error("Unable to send message=[{}] due to : {}", message, ex.getMessage(), ex);
// //         }
// //     });
// // }

// public void sendEventsToTopic(Customer customer) {
//     try {
//         CompletableFuture<SendResult<String, Object>> future = template.send("json-msg", customer);
//         future.whenComplete((result, ex) -> {
//             if (ex == null) {
//                 log.info("Sent Customer=[{}] with offset=[{}]", customer, result.getRecordMetadata().offset());
//             } else {
//                 log.error("Unable to send Customer=[{}] due to : {}", customer, ex.getMessage(), ex);
//             }
//         });
//     } catch (Exception ex) {
//         log.error("Exception while sending Customer message: {}", ex.getMessage(), ex);
//     }
// }