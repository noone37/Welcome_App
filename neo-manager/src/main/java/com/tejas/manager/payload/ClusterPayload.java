package com.tejas.manager.payload;

import com.tejas.manager.dto.*;

import lombok.*;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClusterPayload {

    AgentDTO agentDTO;
    ClusterDTO clusterDTO;
}
