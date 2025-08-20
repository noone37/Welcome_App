package com.tejas.manager.dto;

import java.util.List;
import java.util.Map;

import com.tejas.manager.entity.*;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentDTO {

    private String agentName;
    private String agentIp;
    // private String freeSpace;
    // private String capacity;
    private String usedSpace;
    private String freeSpace;
    private String capacity;
    private List<Map<String, String>> inetAddress;
    private List<Map<String, String>> reservedPorts;
    private List<AddressPoolDTO> addressPoolDTOList;

    // Convert Entity to DTO
    public static AgentDTO fromEntity(Agent agent) {
        if (agent == null)
            return null;
        return new AgentDTO(
                agent.getAgentName(),
                agent.getAgentIp(),
                agent.getUsedSpace(),
                agent.getFreeSpace(),
                agent.getCapacity(),
                agent.getInetAddress(),
                agent.getReservedPorts(),
                agent.getAddressPoolList() != null ? agent.getAddressPoolList().stream()
                        .map(AddressPoolDTO::fromEntity)
                        .toList() : null);
    }

    // Convert DTO to Entity
    public static Agent toEntity(AgentDTO agentDTO) {
        if (agentDTO == null)
            return null;
        Agent agent = new Agent();
        agent.setAgentName(agentDTO.getAgentName());
        agent.setAgentIp(agentDTO.getAgentIp());
        agent.setUsedSpace(agentDTO.getUsedSpace());
        agent.setFreeSpace(agentDTO.getFreeSpace());
        agent.setCapacity(agentDTO.getCapacity());
        agent.setInetAddress(agentDTO.getInetAddress());
        agent.setReservedPorts(agentDTO.getReservedPorts());
        agent.setAddressPoolList(agentDTO.getAddressPoolDTOList() != null ? agentDTO.getAddressPoolDTOList().stream()
                .map(AddressPoolDTO::toEntity)
                .toList() : null);
        return agent;
    }

    public void validateDTO(OperationType operationType) {
        switch (operationType) {
            case CREATE:
                if (capacity == null)
                    throw new NullPointerException("Agent-Capacity must not be null");
            case DELETE, UPDATE, READ:
                if (agentName == null || agentName.isBlank())
                    throw new NullPointerException("Agent-Name must not be null");
                if (agentIp == null || agentIp.isBlank())
                    throw new NullPointerException("Agent-IP must not be null");
                break;
        }
    }
}
