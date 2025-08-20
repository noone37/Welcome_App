package com.tejas.manager.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.tejas.manager.dto.*;
import com.tejas.manager.entity.*;
import com.tejas.manager.service.*;

@Slf4j
@RestController
@RequestMapping("/api/cluster")
public class ClusterController {

    @Autowired
    private ClusterService clusterService;

    // TODO: Param: username from Azure AD Principal

    @GetMapping("/id")
    public ResponseEntity<?> fetchClusterById(@RequestParam Long clusterId) {
        try {
            Cluster existingCluster = clusterService.fetchClusterById(clusterId)
                    .orElseThrow(() -> new RuntimeException("Cluster not found with ID: " + clusterId));
            return new ResponseEntity<>(existingCluster, HttpStatus.OK);
        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/clusterName")
    public ResponseEntity<?> fetchClusterByName(@RequestParam String clusterName) {
        try {
            Cluster existingCluster = clusterService.fetchClusterByName(clusterName);
            if (existingCluster == null)
                throw new RuntimeException("Cluster not found with Name: " + clusterName);
            return new ResponseEntity<>(existingCluster, HttpStatus.OK);
        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/userName")
    public ResponseEntity<?> fetchClustersByUserName(@RequestParam String userName) {
        try {
            List<Cluster> existingClusters = clusterService.fetchClustersByUserName(userName);
            if (existingClusters == null)
                throw new RuntimeException("Clusters not found for user: " + userName);
            return new ResponseEntity<>(existingClusters, HttpStatus.OK);
        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/userNameStatus")
    public ResponseEntity<?> fetchClustersByUserNameAndStatus(
            @RequestParam String userName, @RequestParam Cluster.Status status) {
        try {
            List<Cluster> existingClusters = clusterService.fetchClustersByUserNameAndStatus(userName, status);
            if (existingClusters == null)
                throw new RuntimeException(
                        "Clusters not found for user: " + userName + " with Cluster status: " + status);
            return new ResponseEntity<>(existingClusters, HttpStatus.OK);
        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }



    @PostMapping("/create")
    public ResponseEntity<?> createCluster(
            @RequestParam String userName, @RequestBody ClusterDTO payload) {
        try {
            log.info("[CREATE CLUSTER]: {}", payload);
            Cluster newCluster = clusterService.createCluster(userName, payload);
            return new ResponseEntity<>(newCluster, HttpStatus.CREATED);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @PostMapping("/edit")
    public ResponseEntity<?> editCluster(
            @RequestParam Long clusterId, @RequestBody ClusterDTO payload) {
        try {
            log.info("[EDIT CLUSTER]: {}", payload);
            Cluster updatedCluster = clusterService.editCluster(clusterId, payload);
            return new ResponseEntity<>(updatedCluster, HttpStatus.OK);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteCluster(@RequestParam String clusterName) {
        try {
            log.info("[DELETE CLUSTER]: {}", clusterName);
            Cluster deletedCluster = clusterService.deleteCluster(clusterName);
            return new ResponseEntity<>(deletedCluster, HttpStatus.NO_CONTENT);
        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

    // add authen, author
    @PostMapping("/start")
    public ResponseEntity<?> startCluster(@RequestBody ClusterDTO clusterDTO) {
        try {
            Cluster startedCluster = clusterService.startCluster(clusterDTO);
            return new ResponseEntity<>(startedCluster, HttpStatus.CREATED);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

    // add authen, author
    @PostMapping("/stop")
    public ResponseEntity<?> stopCluster(@RequestBody ClusterDTO clusterDTO) {
        try {
            Cluster stoppedCluster = clusterService.stopCluster(clusterDTO);
            return new ResponseEntity<>(stoppedCluster, HttpStatus.CREATED);
        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());
        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());
        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

    // add authen, author
    @PostMapping("/terminate")
    public ResponseEntity<?> terminateCluster(@RequestBody ClusterDTO clusterDTO) {
        try {
            Cluster terminatedCluster = clusterService.terminateCluster(clusterDTO);
            return new ResponseEntity<>(terminatedCluster, HttpStatus.CREATED);
            // return new ResponseEntity<>(out, HttpStatus.CREATED);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

    // add authen, author
    @PostMapping("/restart")
    public ResponseEntity<?> restartCluster(@RequestBody ClusterDTO clusterDTO) {
        try {
            Cluster restartedCluster = clusterService.restartCluster(clusterDTO);
            return new ResponseEntity<>(restartedCluster, HttpStatus.CREATED);
            // return new ResponseEntity<>(out, HttpStatus.CREATED);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

    // @PostMapping("/fetch-stats")
    // public ResponseEntity<?> fetchClusterStats(@RequestBody ClusterDTO
    // clusterDTO) {
    // try {
    // Cluster startedCluster = clusterService.fetchClusterStats(clusterDTO);
    // return new ResponseEntity<>(startedCluster, HttpStatus.CREATED);
    // // return new ResponseEntity<>(out, HttpStatus.CREATED);
    // } catch (NullPointerException | IllegalArgumentException e) {
    // log.error("[ERROR]: {}", e.getMessage());
    // return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    // .body("[ERROR]: " + e.getMessage());
    // } catch (IllegalAccessError e) {
    // log.error("[ERROR]: {}", e.getMessage());
    // return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
    // .body("[ERROR]: " + e.getMessage());
    // } catch (Exception e) {
    // log.error("[UNEXPECTED ERROR] {}", e.getMessage());
    // return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
    // .body("[UNEXPECTED ERROR] " + e.getMessage());
    // }
    // }

    // TODO: Implement Fetch Cluster Stats Controller
}
