package com.tejas.manager.service;

import lombok.extern.slf4j.Slf4j;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Collections;
import java.util.List;
import com.tejas.manager.dto.*;
import com.tejas.manager.entity.*;
import com.tejas.manager.repository.*;
import com.tejas.manager.util.AddressPoolUtils;
import com.tejas.manager.kafka_payload.KafkaEvenTemplate;
import com.tejas.manager.kafka_service.KafkaEventPublisher;

@Slf4j
@Service
public class ClusterService {

    @Autowired
    private AgentService agentService;

    @Autowired
    private DockerImageService dockerImageService;

    @Autowired
    private KafkaEventPublisher kafkaEventPublisher;

    @Autowired
    private ClusterRepository clusterRepository;

    public Cluster verifyCluster(ClusterDTO clusterDTO, OperationType operationType) {

        if (clusterDTO == null)
            throw new NullPointerException("ClusterDTO must not be null");

        switch (operationType) {
            case CREATE:
                if (clusterRepository.existsByClusterName(clusterDTO.getClusterName()))
                    throw new IllegalAccessError("Duplicate Cluster found with Name: " + clusterDTO.getClusterName());
                return ClusterDTO.toEntity(clusterDTO);

            case UPDATE, DELETE:
                Cluster cluster = clusterRepository.findByClusterName(clusterDTO.getClusterName())
                        .orElseThrow(() -> new IllegalAccessError(
                                "Cluster not found with Name: " + clusterDTO.getClusterName()));
                return cluster;

            default:
                return null;
        }
    }

    public Optional<Cluster> fetchClusterById(Long clusterId) {
        if (clusterId == null)
            throw new IllegalArgumentException("Cluster ID must not be null");
        return clusterRepository.findAllByClusterId(clusterId);
    }

    public Cluster fetchClusterByName(String clusterName) {
        if (clusterName == null || clusterName.isEmpty())
            throw new IllegalArgumentException("Cluster name cannot be null or empty");
        Cluster cluster = clusterRepository.findByClusterName(clusterName)
                .orElseThrow(() -> new IllegalArgumentException("Cluster not found with Name: " + clusterName));
        return cluster;
    }

    public List<Cluster> fetchClustersByUserName(String userName) {
        if (userName == null || userName.isEmpty())
            throw new IllegalArgumentException("Username cannot be null or empty");
        List<Cluster> clustersList = clusterRepository.findAllByUserName(userName);
        if (clustersList == null || clustersList.isEmpty())
            throw new IllegalArgumentException("Clusters not found for user: " + userName);
        return clustersList;
    }

    public List<Cluster> fetchClustersByUserNameAndAgent(AgentDTO agentDTO, String userName) {
        agentDTO.validateDTO(OperationType.UPDATE);
        Agent agent = agentService.verifyAgent(agentDTO);
        return clusterRepository.findAllByUserNameAndAgent(userName, agent);
    }

    public List<Cluster> fetchClustersByUserNameAndStatus(String userName, Cluster.Status status) {
        if (userName == null || userName.isEmpty())
            throw new IllegalArgumentException("UserName must not be null or empty");
        if (status == null)
            throw new IllegalArgumentException("Status must not be null");
        return clusterRepository.findAllByUserNameAndClusterStatus(userName, status);
    }

    public List<Cluster> fetchClustersByStatus(Cluster.Status status) {
        if (status == null)
            throw new IllegalArgumentException("Status must not be null");
        return clusterRepository.findAllByClusterStatus(status);
    }

    public List<Cluster> fetchClusters(AgentDTO agentDTO) {
        agentDTO.validateDTO(OperationType.UPDATE);
        Agent agent = agentService.verifyAgent(agentDTO);
        return clusterRepository.findAllByAgent(agent);
    }

    @Transactional
    public Cluster updateClusterStatus(String clusterName, Cluster.Status newStatus) {
        Cluster clusterToUpdate = this.fetchClusterByName(clusterName);
        clusterToUpdate.setClusterStatus(newStatus);
        return clusterRepository.save(clusterToUpdate);
    }

    @Transactional
    public Cluster createCluster(String userName, ClusterDTO clusterDTO) {
        // Validate DTOs first (fail fast)
        AgentDTO agentDTO = clusterDTO.getAgentDTO();
        agentDTO.validateDTO(OperationType.UPDATE);
        clusterDTO.validateDTO(OperationType.CREATE);

        // Fetch agent and check cluster name uniqueness
        Agent agent = agentService.verifyAgent(agentDTO);
        if (clusterRepository.existsByClusterName(clusterDTO.getClusterName()))
            throw new IllegalAccessError(
                    "Duplicate Cluster found with Name: " + clusterDTO.getClusterName());

        // Check base name uniqueness using a HashSet for O(1) lookup
        String newBaseName = clusterDTO.getBasicFields().get("baseName").toString();
        if (agent.getClustersList().stream()
                .map(c -> c.getBasicFields().get("baseName"))
                .anyMatch(newBaseName::equals))
            throw new IllegalStateException(
                    "Base Name for simulator must be unique across clusters for the agent");

        // Fetch Docker image and check memory
        Map<String, Object> basicFields = clusterDTO.getBasicFields();
        DockerImage image = dockerImageService.fetchDockerImage(
                basicFields.get("nodeType").toString(), basicFields.get("nodeVersion").toString());
        int clusterSize = Integer.parseInt(basicFields.get("clusterSize").toString());
        double requiredMB = Agent.parseCapacityToMB(image.getRamUsage()) * clusterSize;
        if (!agent.isSufficientSpace(image.getRamUsage(), clusterSize)) {
            throw new IllegalStateException(
                    String.format(
                            "Agent does not have sufficient memory to add this cluster." +
                                    "Required: %.2fMB, Available: %s",
                            requiredMB, agent.getFreeSpace()));
        }

        // Generate and check address pool overlap (minimize allocations)
        String startIp = basicFields.get("startIp").toString();
        int startPort = Integer.parseInt(basicFields.get("startPort").toString());
        String rangeBy = basicFields.get("rangeBy").toString();
        AddressPool allottedAddressPool = AddressPoolUtils.generateAddressPoolRange(
                startIp, startPort, clusterSize, rangeBy);

        AddressPoolUtils.isOverlapping(allottedAddressPool, agent.getAddressPoolList());

        // Create new cluster entity directly from DTO
        Cluster newCluster = ClusterDTO.toEntity(clusterDTO);
        newCluster.setAddressPool(allottedAddressPool);
        newCluster.setUserName(userName);

        // Update agent relationships and memory usage
        agent.addCluster(newCluster);
        agent.addAddressPool(allottedAddressPool);
        String updatedUsedSpace = Agent.addCapacity(agent.getUsedSpace(),
                Agent.timesOfCapacity(image.getRamUsage(), clusterSize));
        agent.setUsedSpace(updatedUsedSpace);
        agent.setFreeSpace(Agent.subtractCapacity(agent.getCapacity(), updatedUsedSpace));

        // Save and return
        return clusterRepository.save(newCluster);
    }

    @Transactional
    public Cluster editCluster(Long clusterId, ClusterDTO clusterDTO) {
        Cluster existing = clusterRepository.findById(clusterId)
                .orElseThrow(() -> new EntityNotFoundException("Cluster not found with ID: " + clusterId));

        clusterDTO.validateDTO(OperationType.UPDATE);

        // Extract updated fields with fallback to existing ones
        String newClusterName = clusterDTO.getClusterName();
        Map<String, Object> newBasicFields = clusterDTO.getBasicFields() != null
                ? clusterDTO.getBasicFields()
                : existing.getBasicFields();

        String newBaseName = (String) newBasicFields.get("baseName");
        int newClusterSize = Integer.parseInt(newBasicFields.get("clusterSize").toString());
        String nodeType = (String) newBasicFields.get("nodeType");
        String nodeVersion = (String) newBasicFields.get("nodeVersion");

        // Check clusterName uniqueness globally except for this cluster
        if (!newClusterName.equals(existing.getClusterName()) &&
                clusterRepository.existsByClusterName(newClusterName)) {
            throw new IllegalStateException("Cluster name must be globally unique");
        }

        // Check baseName uniqueness globally except for this cluster via efficient
        // query
        if (!newBaseName.equals(existing.getBasicFields().get("baseName"))) {
            boolean baseNameExists = clusterRepository.existsByBasicFieldsBaseNameAndClusterIdNot(newBaseName,
                    clusterId);
            // You need to implement this method in clusterRepository using a JPQL or native
            // query
            if (baseNameExists) {
                throw new IllegalStateException("Base name must be globally unique");
            }
        }

        DockerImage image = dockerImageService.fetchDockerImage(nodeType, nodeVersion);
        double imageMB = Agent.parseCapacityToMB(image.getRamUsage());

        Agent oldAgent = existing.getAgent();
        Agent newAgent = oldAgent;
        boolean agentChanged = false;

        // Detect agent change
        if (clusterDTO.getAgentDTO() != null) {
            String newAgentName = clusterDTO.getAgentDTO().getAgentName();
            if (!Objects.equals(newAgentName, oldAgent.getAgentName())) {
                newAgent = agentService.fetchAgentByName(newAgentName);
                agentChanged = true;
            }
        }

        int oldClusterSize = Integer.parseInt(existing.getBasicFields().get("clusterSize").toString());

        // Memory check - early fail for insufficient space
        if (agentChanged) {
            double requiredMB = imageMB * newClusterSize;
            if (!newAgent.isSufficientSpace(image.getRamUsage(), newClusterSize)) {
                throw new IllegalStateException(
                        String.format("Target agent lacks memory. Required: %.2fMB, Available: %s",
                                requiredMB, newAgent.getFreeSpace()));
            }
        } else if (newClusterSize > oldClusterSize) {
            int delta = newClusterSize - oldClusterSize;
            double deltaMB = imageMB * delta;
            if (!oldAgent.isSufficientSpace(String.format("%.2fMB", deltaMB))) {
                throw new IllegalStateException(
                        String.format("Agent lacks memory to increase cluster size. Needed: %.2fMB, Available: %s",
                                deltaMB, oldAgent.getFreeSpace()));
            }
        }

        // Prepare new address pool if any changes
        AddressPool newAddressPool = null;
        boolean addressPoolUpdated = false;
        if (clusterDTO.getAddressPoolDTO() != null || clusterDTO.getBasicFields() != null) {
            String startIp = (String) newBasicFields.get("startIp");
            int startPort = Integer.parseInt(newBasicFields.get("startPort").toString());
            String rangeBy = (String) newBasicFields.get("rangeBy");

            newAddressPool = AddressPoolUtils.generateAddressPoolRange(startIp, startPort, newClusterSize, rangeBy);

            // Filter out existing pool from newAgent's pools once (avoid new list creation)
            List<AddressPool> existingPools = newAgent.getAddressPoolList();
            for (AddressPool ap : existingPools)
                if (!ap.getAddrpoolId().equals(existing.getAddressPool().getAddrpoolId()))
                    AddressPoolUtils.isOverlapping(newAddressPool, Collections.singletonList(ap));

            addressPoolUpdated = true;
        }

        // Memory and relationship updates - minimize object creations
        if (agentChanged)

        {
            // Remove old links and update old agent memory usage
            oldAgent.getClustersList().remove(existing);
            oldAgent.getAddressPoolList().remove(existing.getAddressPool());
            oldAgent.setUsedSpace(Agent.subtractCapacity(oldAgent.getUsedSpace(),
                    Agent.timesOfCapacity(image.getRamUsage(), oldClusterSize)));
            oldAgent.setFreeSpace(Agent.addCapacity(oldAgent.getFreeSpace(),
                    Agent.timesOfCapacity(image.getRamUsage(), oldClusterSize)));

            // Add cluster and address pool to new agent
            newAgent.addCluster(existing);
            if (addressPoolUpdated) {
                if (newAddressPool != null) {
                    newAddressPool.setAgent(newAgent);
                    newAgent.addAddressPool(newAddressPool);
                }
            }

            newAgent.setUsedSpace(Agent.addCapacity(newAgent.getUsedSpace(),
                    Agent.timesOfCapacity(image.getRamUsage(), newClusterSize)));
            newAgent.setFreeSpace(Agent.subtractCapacity(newAgent.getFreeSpace(),
                    Agent.timesOfCapacity(image.getRamUsage(), newClusterSize)));

            existing.setAgent(newAgent);
        } else {
            // Same agent, update memory delta if needed
            int delta = newClusterSize - oldClusterSize;
            if (delta != 0) {
                String deltaMB = Agent.timesOfCapacity(image.getRamUsage(), Math.abs(delta));
                if (delta > 0) {
                    oldAgent.setUsedSpace(Agent.addCapacity(oldAgent.getUsedSpace(), deltaMB));
                    oldAgent.setFreeSpace(Agent.subtractCapacity(oldAgent.getFreeSpace(), deltaMB));
                } else {
                    oldAgent.setUsedSpace(Agent.subtractCapacity(oldAgent.getUsedSpace(), deltaMB));
                    oldAgent.setFreeSpace(Agent.addCapacity(oldAgent.getFreeSpace(), deltaMB));
                }
            }

            if (addressPoolUpdated) {
                if (newAddressPool != null) {
                    newAddressPool.setAgent(oldAgent);
                    oldAgent.getAddressPoolList().remove(existing.getAddressPool());
                    oldAgent.addAddressPool(newAddressPool);
                }
            }
        }

        // Update final fields
        existing.setClusterName(newClusterName);
        existing.setBasicFields(newBasicFields);
        existing.setEnvironmentFields(clusterDTO.getEnvironmentFields());
        existing.setVolumeFields(clusterDTO.getVolumeFields());
        existing.setClusterStatus(clusterDTO.getClusterStatus());
        existing.setUserName(clusterDTO.getUserName());

        if (addressPoolUpdated) {
            existing.setAddressPool(newAddressPool);
        }

        return clusterRepository.save(existing);
    }

    @Transactional
    public Cluster deleteCluster(String clusterName) {
        Cluster clusterToDelete = this.fetchClusterByName(clusterName);

        if (clusterToDelete.getClusterStatus() != Cluster.Status.DOWN)
            throw new IllegalStateException("Cluster must be DOWN to be Deleted...!");

        Agent agent = clusterToDelete.getAgent();
        Map<String, Object> basicFields = clusterToDelete.getBasicFields();

        // Fetch DockerImage and clusterSize only once
        String nodeType = basicFields.get("nodeType").toString();
        String nodeVersion = basicFields.get("nodeVersion").toString();
        int clusterSize = Integer.parseInt(basicFields.get("clusterSize").toString());
        DockerImage image = dockerImageService.fetchDockerImage(nodeType, nodeVersion);

        // Calculate used space to subtract only once
        String usedSpaceToSubtract = Agent.timesOfCapacity(image.getRamUsage(), clusterSize);

        // Update agent's used and free space efficiently
        String updatedUsedSpace = Agent.subtractCapacity(agent.getUsedSpace(), usedSpaceToSubtract);
        agent.setUsedSpace(updatedUsedSpace);
        agent.setFreeSpace(Agent.subtractCapacity(agent.getCapacity(), updatedUsedSpace));

        // Remove address pool from agent to free up space
        agent.getAddressPoolList().remove(clusterToDelete.getAddressPool());

        // Remove cluster from agent's cluster list
        agent.getClustersList().remove(clusterToDelete);

        // Delete cluster
        clusterRepository.delete(clusterToDelete);

        return clusterToDelete;
    }

    // TODO: Add Authen, Author
    public Cluster startCluster(ClusterDTO raw) {

        Cluster cluster = this.fetchClusterByName(raw.getClusterName());

        if (cluster.getClusterStatus() != Cluster.Status.DOWN)
            throw new IllegalStateException("Cluster must be DOWN to be started...!");

        List<String> networkAddressList = AddressPoolUtils.getIpPortListFromPool(cluster.getAddressPool());

        Map<String, Object> basicFields = cluster.getBasicFields();
        String dockerImageUrl = dockerImageService.fetchDockerImageUrlByNameAndVersion(
                basicFields.get("nodeType").toString(),
                basicFields.get("nodeVersion").toString());
        basicFields.put("nodeType", dockerImageUrl);
        String rangeByValue = AddressPoolUtils.detectRangeBy(cluster.getAddressPool());
        basicFields.put("rangeBy", rangeByValue);

        Agent curAgent = cluster.getAgent();
        kafkaEventPublisher.sendEvent(
                cluster.getAgent().getAgentName(), "cluster-start",
                Map.of(
                        "agent-info", Map.of("agentName", curAgent.getAgentName(), "agentIp", curAgent.getAgentIp()),
                        // "agent-info", KafkaEvenTemplate.convertToMap(cluster.getAgent()),
                        "cluster-info", KafkaEvenTemplate.convertToMap(cluster),
                        "networkAddressList", networkAddressList));
        return cluster;
    }

    public Cluster stopCluster(ClusterDTO raw) {
        Cluster cluster = this.fetchClusterByName(raw.getClusterName());
        if (cluster.getClusterStatus() != Cluster.Status.UP)
            throw new IllegalStateException("Cluster must be UP to be Stopped...!");
        cluster = updateClusterStatus(raw.getClusterName(), Cluster.Status.DOWN);
        kafkaEventPublisher.sendEvent(
                cluster.getAgent().getAgentName(), "cluster-stop",
                Map.of(
                        "agent-info", KafkaEvenTemplate.convertToMap(cluster.getAgent()),
                        "cluster-info", KafkaEvenTemplate.convertToMap(cluster)));
        return cluster;
    }

    public Cluster terminateCluster(ClusterDTO raw) {

        Cluster cluster = this.fetchClusterByName(raw.getClusterName());
        if (cluster.getClusterStatus() != Cluster.Status.UP)
            throw new IllegalStateException("Cluster must be UP to be Terminated...!");
        cluster = updateClusterStatus(raw.getClusterName(), Cluster.Status.DOWN);
        kafkaEventPublisher.sendEvent(
                cluster.getAgent().getAgentName(), "cluster-terminate",
                Map.of(
                        "agent-info", KafkaEvenTemplate.convertToMap(cluster.getAgent()),
                        "cluster-info", KafkaEvenTemplate.convertToMap(cluster)));
        return cluster;
    }

    public Cluster restartCluster(ClusterDTO raw) {

        Cluster cluster = this.fetchClusterByName(raw.getClusterName());
        if (cluster.getClusterStatus() != Cluster.Status.UP)
            throw new IllegalStateException("Cluster must be UP to be Restarted...!");
        cluster = updateClusterStatus(raw.getClusterName(), Cluster.Status.DOWN);
        kafkaEventPublisher.sendEvent(
                cluster.getAgent().getAgentName(), "cluster-restart",
                Map.of(
                        "agent-info", KafkaEvenTemplate.convertToMap(cluster.getAgent()),
                        "cluster-info", KafkaEvenTemplate.convertToMap(cluster)));
        return cluster;
    }

}
