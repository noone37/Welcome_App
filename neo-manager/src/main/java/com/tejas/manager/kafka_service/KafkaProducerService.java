// package com.tejas.manager.kafka_service;

// import java.util.HashMap;
// import lombok.extern.slf4j.Slf4j;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.kafka.core.KafkaTemplate;
// import org.springframework.stereotype.Service;

// import com.fasterxml.jackson.core.JsonProcessingException;
// import com.fasterxml.jackson.databind.ObjectMapper;
// import com.tejas.manager.dto.ClusterDTO;
// import com.tejas.manager.entity.*;
// import com.tejas.manager.kafka_payload.AgentTaskKafka;
// import com.tejas.manager.repository.DockerImageRepository;


// @Service
// @Slf4j
// public class KafkaProducerService {

//     @Autowired
//     public DockerImageRepository dockerImageRepository;

//     @Autowired
//     private ObjectMapper objectMapper;

//     @Autowired
//     public KafkaTemplate<String, String> kafkaTemplate;
//     // public KafkaTemplate<String, AgentTaskKafka> kafkaTemplate;

//     public void sendTaskToAgent(Agent agent, Cluster cluster, String eventType) {

//         AgentTaskKafka atk = new AgentTaskKafka();
//         atk.setAgentIp(agent.getAgentIp());
//         atk.setEventType(eventType);

//         atk.setDockerImage(
//                 dockerImageRepository.findByImageName(cluster.getNodeType().toString())
//                         .orElseThrow(() -> new IllegalArgumentException(
//                                 "Docker image not found for node type: " + cluster.getNodeType()))
//                         .getImageUrl());

//         atk.setCluster(ClusterDTO.fromEntity(cluster));
//         for (Device device : cluster.getDevicesList())
//             atk.getNetworkAddressList().add(
//                     device.getAddressResource().getNetworkAddress());
//         atk.setAdditionalFields(
//                 new HashMap<>() {
//                     {
//                         put("SSH_AUTHENTICATION_TYPE", "1");
//                         put("SSH_USERNAME", "netconf");
//                         put("SSH_PASSWORD", "netconf");
//                         put("SFTP_IP", "192.168.121.2");
//                     }
//                 });

//         // Message<AgentTaskKafka> message = MessageBuilder
//         // .withPayload(atk)
//         // .setHeader(KafkaHeaders.TOPIC, agent.getAgentName())
//         // .build();
//         // kafkaTemplate.send(message);

//         try {
//             String jsonPayload = objectMapper.writeValueAsString(atk);
//             kafkaTemplate.send(agent.getAgentName(), jsonPayload);
//             log.info("Sent {} to {} : ", atk, agent);
//         } catch (JsonProcessingException e) {
//             log.error("Error serializing AgentTaskKafka to JSON", e);
//         }
//     }
// }
