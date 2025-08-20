package com.tejas.manager.dto;

import lombok.*;
import com.tejas.manager.entity.AddressPool;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressPoolDTO {

    private String startIp;
    private String stopIp;
    private Integer startPort;
    private Integer stopPort;
    private AgentDTO agentDTO;

    public static AddressPoolDTO fromEntity(AddressPool addressPool) {
        if (addressPool == null)
            return null;
        return new AddressPoolDTO(
                addressPool.getStartIp(),
                addressPool.getStopIp(),
                addressPool.getStartPort(),
                addressPool.getStopPort(),
                AgentDTO.fromEntity(addressPool.getAgent())
            );
    }

    // Convert DTO to Entity
    public static AddressPool toEntity(AddressPoolDTO addressPoolDTO) {
        if (addressPoolDTO == null) return null;
        AddressPool addressPool = new AddressPool();
        addressPool.setStartIp(addressPoolDTO.getStartIp());
        addressPool.setStopIp(addressPoolDTO.getStopIp());
        addressPool.setStartPort(addressPoolDTO.getStartPort());
        addressPool.setStopPort(addressPoolDTO.getStopPort());
        addressPool.setAgent(AgentDTO.toEntity(addressPoolDTO.getAgentDTO()));
        return addressPool;
    }

    public void validateDTO(OperationType operationType) {
        switch (operationType) {
            case CREATE, READ:
                if (startIp==null || stopIp==null ||
                    startPort==null || stopPort==null)
                    throw new NullPointerException("AddressPool-Details must not be null");
            case DELETE, UPDATE:
                // if (agentDTO==null)
                //     throw new NullPointerException("Agent-Info must not be null");
                break;
        }
    }

} 
