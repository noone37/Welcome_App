package com.tejas.manager.service;

import jakarta.transaction.Transactional;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;
import com.tejas.manager.dto.*;
import com.tejas.manager.entity.*;
import com.tejas.manager.repository.*;
import com.tejas.manager.kafka_service.KafkaShutdownService;

@Service
public class AgentService {

    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private KafkaShutdownService kafkaShutdownService;

    public Agent verifyAgent(AgentDTO agentDTO) {
        if (agentDTO == null)
            throw new NullPointerException("AgentDTO must not be null");

        Agent agent = agentRepository.findByAgentName(agentDTO.getAgentName())
                .orElseThrow(() -> new IllegalAccessError("Agent not found with Name: " + agentDTO.getAgentName()));

        if (!agentDTO.getAgentIp().equals(agent.getAgentIp()))
            throw new IllegalAccessError("Agent with Incorrect IP: " + agentDTO.getAgentName());

        return agent;
    }

    // Fetch Agents
    public Agent fetchAgentById(Long id) {
        return agentRepository
                .findById(id)
                .orElseThrow(() -> new IllegalAccessError("Agent not found with ID: " + id));
    }

    public Agent fetchAgentByName(String agentName) {
        return agentRepository
                .findByAgentName(agentName)
                .orElseThrow(() -> new IllegalAccessError("Agent not found with Name: " + agentName));
    }

    public Agent fetchAgentByIp(String agentIp) {
        return agentRepository
                .findByAgentName(agentIp)
                .orElseThrow(() -> new IllegalAccessError("Agent not found with IP: " + agentIp));
    }

    // Fetch AddressPools
    public List<AddressPool> fetchAllAddressPoolByAgentId(Long id) {
        return agentRepository
                .findById(id)
                .orElseThrow(() -> new IllegalAccessError("Agent not found with ID: " + id))
                .getAddressPoolList();
    }

    // Fetch Clusters
    public List<Cluster> fetchAllClustersByAgentId(Long id) {
        return agentRepository
                .findById(id)
                .orElseThrow(() -> new IllegalAccessError("Agent not found with ID: " + id))
                .getClustersList();
    }

    public List<Cluster> fetchUserClustersByAgentId(Long agentId, String userName) {
        // return agentRepository.findAllByAgentIdAndUserName(agentId, userName);
        return agentRepository
                .findById(agentId)
                .orElseThrow(() -> new IllegalAccessError("Agent not found with ID: " + agentId))
                .getClustersList()
                .stream().filter(c -> c.getUserName().equals(userName))
                .collect(Collectors.toList());
    }

    public Agent fetchAgentWithUserClusters(Long agentId, String userName) {
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new IllegalAccessError("Agent not found with ID: " + agentId));
        List<Cluster> filteredClusters = agent.getClustersList().stream()
                .filter(cluster -> userName.equals(cluster.getUserName()))
                .collect(Collectors.toList());
        agent.setClustersList(filteredClusters);
        return agent;
    }

    public List<Cluster> fetchClustersByUser(User2DTO user2DTO, String agentName) {
        return this.fetchAllClusters(agentName).stream()
                .filter(f -> f.getUserName().equals(user2DTO.getUsername()))
                .collect(Collectors.toList());
    }

    public List<Cluster> fetchAllClusters(String agentName) {
        return fetchAgentByName(agentName).getClustersList();
    }

    public List<AddressPool> fetchAddressPools(String agentName) {
        return fetchAgentByName(agentName).getAddressPoolList();
    }

    // public List<AgentDTO> fetchAllAddressPools() {
    public List<Agent> fetchAllAddressPools() {
        return fetchAllAgents();
        // .stream().map(agent ->
        // AgentDTO.fromEntity(agent)).collect(Collectors.toList());
    }

    public List<Agent> fetchAllAgents() {
        return agentRepository.findAll();
    }

    @Transactional
    public Agent createOrUpdateAgent(AgentDTO agentDTO) {
        agentDTO.validateDTO(OperationType.CREATE);

        // Find agent by unique IP
        Agent existingAgent = agentRepository.findByAgentIp(agentDTO.getAgentIp()).orElse(new Agent());

        // // Update fields if exists
        if (existingAgent.getAgentIp().isEmpty())
            existingAgent.setAgentIp(agentDTO.getAgentIp());

        existingAgent.setAgentName(agentDTO.getAgentName());
        existingAgent.setUsedSpace(agentDTO.getUsedSpace());
        existingAgent.setFreeSpace(agentDTO.getFreeSpace());
        existingAgent.setCapacity(agentDTO.getCapacity());
        existingAgent.setInetAddress(agentDTO.getInetAddress());
        existingAgent.setReservedPorts(agentDTO.getReservedPorts());

        // double usedMB = Agent.parseCapacityToMB(existingAgent.getUsedSpace());
        // double newCapacityMB = Agent.parseCapacityToMB(agentDTO.getCapacity());

        // if (newCapacityMB < usedMB)
        // throw new IllegalArgumentException(
        // "New capacity cannot be lower than the used space.");

        // existingAgent.setCapacity(agentDTO.getCapacity());
        // existingAgent.setFreeSpace(
        // Agent.subtractCapacity(
        // agentDTO.getCapacity(), existingAgent.getUsedSpace()));
        // existingAgent.setAgentName(agentDTO.getAgentName());
        // existingAgent.setInetAddress(agentDTO.getInetAddress());
        // existingAgent.setReservedPorts(agentDTO.getReservedPorts());
        // return agentRepository.save(existingAgent);
        // }

        return agentRepository.save(existingAgent);
    }

    @Transactional
    public AgentDTO deleteAgent(AgentDTO agentDTO) {

        agentDTO.validateDTO(OperationType.DELETE);
        Agent agentToDelete = agentRepository
                .findByAgentName(agentDTO.getAgentName())
                .orElseThrow(() -> new EntityNotFoundException("Agent with given Name and IP does not exist."));

        if (agentToDelete != null) {
            agentRepository.delete(agentToDelete);
            kafkaShutdownService.shutdownAgent(agentDTO);
            return AgentDTO.fromEntity(agentToDelete);
        }

        throw new IllegalStateException("Failed to delete the agent.");
    }

    @Transactional
    public AgentDTO deleteIfAgentExists(AgentDTO agentDTO) {
        if (agentDTO == null)
            throw new NullPointerException("Agent-Info must not be null");

        // Agent agentToDelete = user.getAgentsList().stream()
        // .filter(a -> a.getAgentName().equals(agentDTO.getAgentName())
        // && a.getAgentIp().equals(agentDTO.getAgentIp()))
        // .findFirst()
        // .orElse(null);

        Agent agentToDelete = agentRepository
                .findByAgentName(agentDTO.getAgentName())
                .orElse(null);

        if (agentToDelete != null) {
            agentRepository.delete(agentToDelete);
            // boolean removed = user.getAgentsList().remove(agentToDelete);
            // if (removed) {
            // agentToDelete.setUser(null);
            // return AgentDTO.fromEntity(agentToDelete);
            // }
        }
        return null;
    }

}

// AgentDTO agentWithPools = new AgentDTO();
// // Set fields using available setters
// agentWithPools.setAgentName(agent.getAgentName());
// agentWithPools.setAgentIp(agent.getAgentIp());
// agentWithPools.setUsed(agent.getUsed());
// // If AgentDTO does not have setAgentId or addAddressPools, consider adding
// them,
// // or use a constructor or builder if available.
// // agentWithPools.setAgentId(agent.getAgentId()); // Uncomment if method
// exists
// agentWithPools.setAddressPools(agent.getAddressPoolList()); // Uncomment if
// method exists
// return agentWithPools;
