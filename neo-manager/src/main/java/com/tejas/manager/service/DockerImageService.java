package com.tejas.manager.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tejas.manager.dto.DockerImageDTO;
import com.tejas.manager.dto.OperationType;
import com.tejas.manager.entity.DockerImage;
import com.tejas.manager.repository.DockerImageRepository;

import org.springframework.beans.factory.annotation.Autowired;

import jakarta.transaction.Transactional;

@Service
public class DockerImageService {

    @Autowired
    private DockerImageRepository dockerImageRepository;

    // public DockerImage validateDockerImage(DockerImageDTO dockerImageDTO) {
    // DockerImage dockerImage =
    // dockerImageRepository.findByImageNameAndImageVersion(
    // dockerImageDTO.getImageName(), dockerImageDTO.getImageVersion())
    // .orElseThrow(() -> new IllegalArgumentException("DockerImage not found with
    // Name: " + dockerImageDTO.getImageName()));
    // return dockerImage;
    // }

    public boolean doesDockerImageExist(DockerImageDTO dockerImageDTO) {
        boolean existsById = false;
        boolean existsByUrl = false;
        boolean existsByNameVersion = false;

        if (dockerImageDTO.getImageId() != null)
            existsById = dockerImageRepository.existsById(dockerImageDTO.getImageId());

        if (dockerImageDTO.getImageUrl() != null)
            existsByUrl = dockerImageRepository.existsByImageUrl(dockerImageDTO.getImageUrl());

        if (dockerImageDTO.getImageName() != null && dockerImageDTO.getImageVersion() != null)
            existsByNameVersion = dockerImageRepository.existsByImageNameAndImageVersion(
                    dockerImageDTO.getImageName(), dockerImageDTO.getImageVersion());

        return existsById || existsByUrl || existsByNameVersion;
    }

    public List<DockerImage> fetchAllDockerImages() {
        return dockerImageRepository.findAll();
    }

    public DockerImage fetchDockerImageById(Long id) {
        return dockerImageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Docker Image not found with ID: " + id));
    }

    public DockerImage fetchDockerImageByUrl(String dockerImageUrl) {
        return dockerImageRepository.findByImageUrl(dockerImageUrl)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Docker Image not found with Url: " + dockerImageUrl));
    }

    public DockerImage fetchDockerImageByNameAndVersion(String dockerImageName, String dockerImageVersion) {
        return dockerImageRepository.findByImageNameAndImageVersion(dockerImageName, dockerImageVersion)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Docker Image not found with Name: " + dockerImageName +
                                " and Version: " + dockerImageVersion));
    }


    public String fetchDockerImageUrlById(Long id) {
        return dockerImageRepository.findById(id)
                .map(DockerImage::getImageUrl)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Docker Image not found with ID: " + id));
    }

    public String fetchDockerImageUrlByNameAndVersion(String dockerImageName, String dockerImageVersion) {
        return dockerImageRepository.findByImageNameAndImageVersion(dockerImageName, dockerImageVersion)
                .map(DockerImage::getImageUrl)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Docker Image not found with Name: " + dockerImageName +
                                " and Version: " + dockerImageVersion));
    }

    public DockerImage fetchDockerImage(String dockerImageName, String dockerImageVersion) {
        return dockerImageRepository.findByImageNameAndImageVersion(dockerImageName, dockerImageVersion)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Docker Image not found with Name: " + dockerImageName +
                                " and Version: " + dockerImageVersion));
    }


    @Transactional
    public DockerImage createDockerImage(DockerImageDTO dockerImageDTO) {

        dockerImageDTO.validateDTO(OperationType.CREATE);
        if (this.doesDockerImageExist(dockerImageDTO))
            throw new IllegalArgumentException("A Duplicate Docker Image already exists with similar info!");

        DockerImage dockerImage = DockerImageDTO.toEntity(dockerImageDTO);
        return dockerImageRepository.save(dockerImage);
    }

    @Transactional
    public DockerImage deleteDockerImage(DockerImageDTO dockerImageDTO) {

        dockerImageDTO.validateDTO(OperationType.DELETE);
        DockerImage dockerImageToDelete;

        if (dockerImageDTO.getImageId() != null)
            dockerImageToDelete = dockerImageRepository.findById(dockerImageDTO.getImageId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Docker Image not found with ID: " + dockerImageDTO.getImageId()));

        else if (dockerImageDTO.getImageUrl() != null)
            dockerImageToDelete = dockerImageRepository.findByImageUrl(dockerImageDTO.getImageUrl())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Docker Image not found with URL: " + dockerImageDTO.getImageUrl()));

        else if (dockerImageDTO.getImageName() != null && dockerImageDTO.getImageVersion() != null)
            dockerImageToDelete = dockerImageRepository.findByImageNameAndImageVersion(
                    dockerImageDTO.getImageName(), dockerImageDTO.getImageVersion())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Docker Image not found with Name: " + dockerImageDTO.getImageName() +
                                    " and Version: " + dockerImageDTO.getImageVersion()));

        else
            throw new IllegalArgumentException(
                    "For DELETE: Provide either imageID imageUrl or both imageName and imageVersion");

        dockerImageRepository.delete(dockerImageToDelete);
        return dockerImageToDelete;
    }

}
