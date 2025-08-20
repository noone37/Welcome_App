package com.tejas.manager.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tejas.manager.dto.DockerImageDTO;
import com.tejas.manager.entity.*;
import com.tejas.manager.service.DockerImageService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/docker-image")
public class DockerImageController {

    @Autowired
    private DockerImageService dockerImageService;

    @GetMapping("/fetch-all")
    public ResponseEntity<?> fetchAllDockerImages() {
        try {
            List<DockerImage> dockerImagesList = dockerImageService.fetchAllDockerImages();
            return new ResponseEntity<>(dockerImagesList, HttpStatus.OK);
        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

    @GetMapping("/id")
    public ResponseEntity<?> fetchDockerImageById(@RequestParam Long id) {
        try {
            DockerImage existingDockerImage = dockerImageService.fetchDockerImageById(id);
            return new ResponseEntity<>(existingDockerImage, HttpStatus.OK);
        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());
        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

    @GetMapping("/image-url")
    public ResponseEntity<?> fetchDockerImageByUrl(@RequestParam String dockerImageUrl) {
        try {
            DockerImage existingDockerImage = dockerImageService.fetchDockerImageByUrl(dockerImageUrl);
            return new ResponseEntity<>(existingDockerImage, HttpStatus.OK);
        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());
        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

    @GetMapping("/image-name-version")
    public ResponseEntity<?> fetchDockerImageByNameAndVersion(
            @RequestParam String imageName, @RequestParam String imageVersion) {
        try {
            DockerImage existingDockerImage = dockerImageService.fetchDockerImageByNameAndVersion(imageName,
                    imageVersion);
            return new ResponseEntity<>(existingDockerImage, HttpStatus.OK);
        } catch (NullPointerException | IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());
        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }


    @PostMapping("/create")
    public ResponseEntity<?> createDockerImage(@RequestBody DockerImageDTO dockerImageDTO) {
        try {
            DockerImage savedDockerImage = dockerImageService.createDockerImage(dockerImageDTO);
            return new ResponseEntity<>(savedDockerImage, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteDockerImage(@RequestBody DockerImageDTO dockerImageDTO) {
        try {
            DockerImage deletedDockerImage = dockerImageService.deleteDockerImage(dockerImageDTO);
            return new ResponseEntity<>(deletedDockerImage, HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            log.error("[ERROR]: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("[ERROR]: " + e.getMessage());

        } catch (Exception e) {
            log.error("[UNEXPECTED ERROR] {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("[UNEXPECTED ERROR] " + e.getMessage());
        }
    }

}
