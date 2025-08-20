package com.tejas.manager.kafka_service;

import lombok.extern.slf4j.Slf4j;
import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.beans.factory.annotation.Autowired;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;
import com.tejas.manager.dto.*;
import com.tejas.manager.service.*;
import com.tejas.manager.entity.Agent;
import com.tejas.manager.entity.Cluster;
import com.tejas.manager.kafka_payload.KafkaEvenTemplate;


@Slf4j
@Service
public class KafkaConsumerService {

    @Autowired
    private KafkaShutdownService kafkaShutdownService;
 
    @Autowired
    private AgentService agentService;

    @Autowired
    private ClusterService clusterService;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(
        topics = "${kafka.topics.agent-request}",
        groupId = "${kafka.consumer.group-id.agent}",
        containerFactory = "agentRequestFactory")
    @Transactional
    @SuppressWarnings("unchecked")
    public void registerAgentIfNotExists(String jsonPayload) {

        try{
            KafkaEvenTemplate message = objectMapper.readValue(jsonPayload, KafkaEvenTemplate.class);
            log.info("Consumed from '[agent-request]': {}", message);

            Map<String, Object> payload = message.getPayload();
            
            Map<String, String> heartBeat = (Map<String, String>) payload.get("HEART_BEAT");
            Map<String, Object> ifNets = (Map<String, Object>) payload.get("IF_NETS");
            // Map<String, Object> inetAddr = (Map<String, Object>) payload.get("IF_NETS");
            // Map<String, Object> bindPorts = (Map<String, Object>) payload.get("IF_NETS");

            AgentDTO agentDTO = new AgentDTO();
            agentDTO.setAgentName(heartBeat.get("AGENT_NAME"));
            agentDTO.setAgentIp(heartBeat.get("AGENT_IP"));
            agentDTO.setUsedSpace(heartBeat.get("USED_MB"));
            agentDTO.setFreeSpace(heartBeat.get("FREE_MB"));
            agentDTO.setCapacity(heartBeat.get("TOTAL_MB"));
            agentDTO.setInetAddress(
                objectMapper.convertValue(
                    ifNets.get("INET_ADDRESSES"),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, 
                        objectMapper.getTypeFactory().constructMapType(Map.class, String.class, String.class)
                    )
                )
            );
            agentDTO.setReservedPorts(
                objectMapper.convertValue(
                    ifNets.get("PORT_BINDS"),
                    objectMapper.getTypeFactory().constructCollectionType(List.class,
                        objectMapper.getTypeFactory().constructMapType(Map.class, String.class, String.class)
                    )
                )
            );

            try{
                Agent regAgent = agentService.createOrUpdateAgent(agentDTO);
                log.info("Self Registered Agent: {}", regAgent);

            } catch (NullPointerException | IllegalAccessError | IllegalArgumentException e) {
                log.error("[ERROR: Self Registered Agent]: {}", e.getMessage(), e);
                kafkaShutdownService.shutdownAgent(agentDTO);
                throw e;  // required
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error("Kafka Listener failed to process agent registration", e);
            throw new RuntimeException("Kafka Listener error", e);  // required
        }

    }


    @KafkaListener(
        topics = "${kafka.topics.agent-response}",
        groupId = "${kafka.consumer.group-id.agent}",
        containerFactory = "agentResponseFactory")
    @Transactional
    @SuppressWarnings("unchecked")
    public void agentResponse(String jsonPayload) {

        try{
            KafkaEvenTemplate message = objectMapper.readValue(jsonPayload, KafkaEvenTemplate.class);
            log.info("Consumed from '[agent-response]': {}", message);

            String eventType = message.getEventType();
            Map<String, Object> payload = message.getPayload();

            // String agentName = payload.get("agentName").toString();
            // String agentIp = payload.get("agentIp").toString();
            String clusterName = payload.get("clusterName").toString();
            String status = payload.get("status").toString();
            String description = payload.get("description").toString();

            switch(eventType) {
                case "cluster-start":
                case "cluster-start-withoutconfig":

                    if (status.contains("ERROR"))
                        log.error("[kaFka][cluster-start]: {} -> {}", status, description);
                    else {
                        log.info("[kaFka][cluster-start]: {} -> {}", status, description);
                        // clusterService.updateDeviceAndAddressResourceStatus(
                            //     clusterName, Device.Status.RUNNING,
                            //     AddressResource.Status.UP);
                        clusterService.updateClusterStatus(clusterName, Cluster.Status.UP);
                        // TODO: Send Success-Event To Client
                    }

                break;
                case "cluster-stop":

                    log.info("[kaFka][cluster-stop]: {} -> {}", status, description);
                    // clusterService.updateDeviceAndAddressResourceStatus(
                        //     clusterName, Device.Status.WAITING,
                        //     AddressResource.Status.BLOCKED);
                    // clusterService.updateClusterStatus(clusterName, Cluster.Status.DOWN);
                    // TODO: Send Success-Event To Client

                    break;
                case "cluster-terminate":

                    log.info("[kaFka][cluster-terminate]: {} -> {}", status, description);
                    // clusterService.updateDeviceAndAddressResourceStatus(
                        //     clusterName, Device.Status.TERMINATED,
                        //     AddressResource.Status.BLOCKED);
                    // clusterService.updateClusterStatus(clusterName, Cluster.Status.DOWN);
                    // TODO: Send Success-Event To Client
                    // clusterService.updateClusterStatus(clusterName, Cluster.Status.DOWN);

                break;
                case "cluster-stats":

                    Map<String, Map<String, String>> statsResult =
                        (Map<String, Map<String, String>>) payload.get("stats");
                    log.info("[kaFka][cluster-terminate]: {} -> {}", status, description);
                    log.info("Simulator-Stats:\n{}", statsResult);
                    // TODO: Send Stats-Event To Client

                break;
                case "cluster-restart":

                    log.info("[kaFka][cluster-restart]: {} -> {}", status, description);
                    clusterService.updateClusterStatus(clusterName, Cluster.Status.UP);
                    // TODO: Send Stats-Event To Client

                break;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    // @KafkaListener(
    //     topics = "${kafka.topics.device-stats}",
    //     groupId = "${kafka.consumer.group-id.agent}",
    //     containerFactory = "deviceStatsFactory")
    // @Transactional
    // public void deviceStats(String jsonPayload) {
    //     try{
    //         KafkaEvenTemplate message = objectMapper.readValue(jsonPayload, KafkaEvenTemplate.class);
    //         log.info("Consumed from '[device-stats]': {}", message);

    //     } catch (Exception e) {
    //         e.printStackTrace();
    //     }

    // }


}

/*
{
	"eventId": "2672a82e-a19e-46ef-aba7-cad3529b570b",
	"eventType": "register-agent",
	"timestamp": "2025-06-03T07:24:21.034414791Z",
	"payload": {
		"AGENT_IP": "192.168.121.2",
		"AGENT_NAME": "agent-192.168.121.2",
		"USERNAME": "admin"
		"PASSWORD": "Admin@123",
	}
}
*/
