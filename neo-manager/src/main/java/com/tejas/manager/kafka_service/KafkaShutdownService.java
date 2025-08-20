package com.tejas.manager.kafka_service;

import java.util.Map;
import lombok.extern.slf4j.Slf4j;
// import com.tejas.manager.dto.UserDTO;
import com.tejas.manager.dto.AgentDTO;
import com.tejas.manager.kafka_payload.KafkaEvenTemplate;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;


@Slf4j
@Service
public class KafkaShutdownService {

    @Autowired
    private KafkaEventPublisher kafkaEventPublisher;

    // @Autowired
    // private ApplicationContext appContext;
    // private AgentService agentService;

    public void shutdownAgent(AgentDTO agentDTO) {

        Map<String, Object> jsonPayload = KafkaEvenTemplate.convertToMap(agentDTO);
        // jsonPayload.put("command", "SHUTDOWN");

        Map<String, Object> kafkaPayload = Map.of(
            "agent-info", jsonPayload
        );

        kafkaEventPublisher.sendEvent(
            agentDTO.getAgentName(), "agent-shutdown",
            kafkaPayload
        );
        log.info("SHUTDOWN Kafka-Event Sent to {} : {}", agentDTO.getAgentName(), jsonPayload);

        // AgentDTO deletedAgentDTO = appContext
        //                                 .getBean(AgentService.class)
        //                                 .deleteIfAgentExists(agentDTO);
        // log.info("Deleted from DB {} : ", deletedAgentDTO);

    }
}
