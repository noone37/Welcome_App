package com.tejas.manager.dto;

import lombok.*;
import java.util.Map;

import com.tejas.manager.entity.Cluster;
import com.tejas.manager.entity.Cluster.Status;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClusterDTO {

    private String userName;
    private String clusterName;
    private Status clusterStatus = Status.DOWN;
    private Map<String, Object> basicFields;
    private Map<String, Object> environmentFields;
    private Map<String, Object> volumeFields;

    private AddressPoolDTO addressPoolDTO;
    private AgentDTO agentDTO;


    public static ClusterDTO fromEntity(Cluster cluster) {
        if (cluster == null)    return null;
        return new ClusterDTO(
                cluster.getUserName(),
                cluster.getClusterName(),
                cluster.getClusterStatus(),
                cluster.getBasicFields(),
                cluster.getEnvironmentFields(),
                cluster.getVolumeFields(),
                AddressPoolDTO.fromEntity(cluster.getAddressPool()),
                AgentDTO.fromEntity(cluster.getAgent())
            );
    }

    // Convert DTO to Entity
    public static Cluster toEntity(ClusterDTO clusterDTO) {
        if (clusterDTO == null) return null;
        Cluster cluster = new Cluster();
        cluster.setUserName(clusterDTO.getUserName());
        cluster.setClusterName(clusterDTO.getClusterName());
        cluster.setClusterStatus(clusterDTO.getClusterStatus());
        cluster.setBasicFields(clusterDTO.getBasicFields());
        cluster.setEnvironmentFields(clusterDTO.getEnvironmentFields());
        cluster.setVolumeFields(clusterDTO.getVolumeFields());
        // cluster.setAgent(AgentDTO.toEntity(clusterDTO.getAddressPoolDTO().getAgentDTO()));
        return cluster;
    }

    public void validateDTO(OperationType operationType) {
        switch (operationType) {
            case CREATE, READ:
                if (clusterStatus==null || basicFields==null || environmentFields==null)
                    throw new NullPointerException("Cluster-Details must not be null");
                if (agentDTO==null)
                    throw new NullPointerException("Agent must not be null");
            case DELETE, UPDATE:
                if (clusterName==null)
                    throw new NullPointerException("Cluster-Name must not be null");
                break;
        }
    }
}
