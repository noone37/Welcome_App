// package com.tejas.manager.scheduler;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.scheduling.annotation.Scheduled;
// import org.springframework.stereotype.Component;

// import com.tejas.manager.entity.Agent;
// import com.tejas.manager.kafka_payload.KafkaEvenTemplate;
// import com.tejas.manager.kafka_service.KafkaEventPublisher;
// import com.tejas.manager.service.AgentService;

// import lombok.extern.slf4j.Slf4j;

// @Slf4j
// @Component
// public class AgentMemoScheduler {

//     @Autowired
//     private AgentService agentService;

//     @Autowired
//     private KafkaEventPublisher kafkaEventPublisher;

//     @Scheduled(fixedRate = 60_000)
//     public void ramReminder() {
//         log.info("RAM Memo Task executed at: {}", java.time.LocalTime.now());
//         for (Agent agent : agentService.fetchAllAgents())
//             kafkaEventPublisher.sendEvent(
//                     agent.getAgentName(), "sys-ram-stats",
//                     KafkaEvenTemplate.convertToMap(agent));
//     }
// }
