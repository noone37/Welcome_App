package com.tejas.manager.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.tejas.manager.entity.Agent;


@Repository
public interface AgentRepository extends JpaRepository<Agent, Long> {
    Optional<Agent> findByAgentName(String agentName);
    
    Optional<Agent> findByAgentIp(String agentIp);

    Optional<Agent> findByAgentNameAndAgentIp(String agentName, String agentIp);

}
