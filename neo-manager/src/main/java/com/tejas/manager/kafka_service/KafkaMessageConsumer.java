package com.tejas.manager.kafka_service;
// package com.tejas.manager.kafka_service;

// // import com.tejas.manager.dto.Customer;
// import org.springframework.kafka.annotation.KafkaListener;
// import org.springframework.stereotype.Service;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;

// @Service
// public class KafkaMessageConsumer {

//     private static final Logger logger = LoggerFactory.getLogger(KafkaMessageConsumer.class);

//     @KafkaListener(topics = "Agent-Reply", groupId = "manager-group")
//     public void consumeStringMessage(String message) {
//         logger.info("Received message from Agent-Task topic: {}", message);
//     }

//     // @KafkaListener(topics = "json-msg", groupId = "json-msg-group", containerFactory = "customerKafkaListenerContainerFactory")
//     // public void consumeJsonMessage(Customer customer) {
//     //     logger.info("Received Customer from json-msg topic: {}", customer);
//     // }
// }
