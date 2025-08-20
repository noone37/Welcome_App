package com.tejas.manager.controller;


import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import com.tejas.manager.dto.*;
import com.tejas.manager.entity.*;
import com.tejas.manager.service.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.*;


@Slf4j
@RestController
@RequestMapping("/api/agent")
public class AgentController {

    @Autowired
    private AgentService agentService;

    @Operation(summary = "Fetch all agents", description = "Retrieves all agents")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of agents retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "401", description = "Unauthorized access"),
        @ApiResponse(responseCode = "500", description = "Unexpected server error")
    })
    @GetMapping("/fetch-all")
    public ResponseEntity<?> fetchAllAgents() {
        try {
            List<Agent> agentsList = agentService.fetchAllAgents();
            // List<AgentDTO> agentsDTOList = agentService
            //                                     .fetchAllAgents().stream()
            //                                     .map(AgentDTO::fromEntity)
            //                                     .toList();
            return new ResponseEntity<>(agentsList, HttpStatus.OK);
        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }


    @PostMapping("/create")
    public ResponseEntity<?> createAgent(@RequestBody AgentDTO agentDTO) {
        try {
            Agent savedAgent = agentService.createOrUpdateAgent(agentDTO);
            return new ResponseEntity<>(savedAgent, HttpStatus.CREATED);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[ERROR]: An unexpected error occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] "+e.getMessage());
        }
    }

    @DeleteMapping("/shutdown")
    public ResponseEntity<?> deleteAgent(@RequestBody AgentDTO agentDTO) {
        try {
            AgentDTO savedAgentDTO = agentService.deleteAgent(agentDTO);
            return new ResponseEntity<>(savedAgentDTO, HttpStatus.NO_CONTENT);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (EntityNotFoundException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[ERROR]: An unexpected error occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] "+e.getMessage());
        }
    }

    @GetMapping("/fetch-clusters")
    public ResponseEntity<?> fetchClustersByUser(
        // @AuthenticationPrincipal Jwt jwt,
        @RequestParam String userName,
        @RequestParam String agentName
    ) {
        try {
            // User2DTO user2dto = new User2DTO(jwt.getClaimAsString("email"));
            User2DTO user2dto = new User2DTO(userName);
            List<Cluster> userClustersList = agentService.fetchClustersByUser(user2dto, agentName);
            return new ResponseEntity<>(userClustersList, HttpStatus.CREATED);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[ERROR]: An unexpected error occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] "+e.getMessage());
        }
    }

    // ADMIN || GRP-MANAGER
    @GetMapping("/fetch-all-clusters")
    public ResponseEntity<?> fetchAllClusters(
        // @AuthenticationPrincipal Jwt jwt,
        @RequestParam String agentName
    ) {
        try {
            // User2DTO user2dto = new User2DTO(jwt.getClaimAsString("email"));
            List<Cluster> userClustersList = agentService.fetchAllClusters(agentName);
            return new ResponseEntity<>(userClustersList, HttpStatus.CREATED);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[ERROR]: An unexpected error occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] "+e.getMessage());
        }
    }

    @GetMapping("/fetch-address-pools")
    public ResponseEntity<?> fetchAddressPools(
        // @AuthenticationPrincipal Jwt jwt,
        @RequestParam String agentName
    ) {
        try {
            // User2DTO user2dto = new User2DTO(jwt.getClaimAsString("email"));
            List<AddressPool> addressPoolsList = agentService.fetchAddressPools(agentName);
            return new ResponseEntity<>(addressPoolsList, HttpStatus.CREATED);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[ERROR]: An unexpected error occurred: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] "+e.getMessage());
        }
    }

    @GetMapping("/fetch-all-address-pools")
    public ResponseEntity<?> fetchAllAddressPools(
        // @AuthenticationPrincipal Jwt jwt,
    ) {
        try {
            // User2DTO user2dto = new User2DTO(jwt.getClaimAsString("email"));
            List<Agent> addressPoolsList = agentService.fetchAllAddressPools();
            return new ResponseEntity<>(addressPoolsList, HttpStatus.OK);

        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (IllegalAccessError e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[ERROR]: An unexpected error occurred: {}", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] "+e.getMessage());
        }
    }

}
