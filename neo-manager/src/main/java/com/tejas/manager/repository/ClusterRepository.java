package com.tejas.manager.repository;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.tejas.manager.entity.Agent;
import com.tejas.manager.entity.Cluster;
import com.tejas.manager.entity.Cluster.Status;

@Repository
public interface ClusterRepository extends JpaRepository<Cluster, Long> {

    @Query(value = "SELECT COUNT(*) FROM clusters WHERE basic_fields->>'baseName' = :baseName AND cluster_id <> :clusterId", nativeQuery = true)
    int countByBaseNameExcludingId(@Param("baseName") String baseName, @Param("clusterId") Long clusterId);

    @Query(value = "SELECT COUNT(*) > 0 FROM clusters c WHERE c.basic_fields->>'baseName' = :baseName AND c.cluster_id <> :excludeId", nativeQuery = true)
    boolean existsByBasicFieldsBaseNameAndClusterIdNot(@Param("baseName") String baseName,
            @Param("excludeId") Long excludeId);

    boolean existsByClusterName(String clusterName);

    Optional<Cluster> findAllByClusterId(Long clusterId);

    Optional<Cluster> findByClusterName(String clusterName);

    List<Cluster> findAllByAgent(Agent agent);

    List<Cluster> findAllByClusterStatus(Status status);

    List<Cluster> findAllByUserName(String userName);

    List<Cluster> findAllByUserNameAndAgent(String userName, Agent agent);

    List<Cluster> findAllByUserNameAndClusterStatus(String userName, Status status);

}
