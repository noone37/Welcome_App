package com.tejas.manager.dto;

import com.tejas.manager.entity.DockerImage;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class DockerImageDTO {

    private Long imageId;
    private String imageName;
    private String imageVersion;
    private String imageUrl;
    private String ramUsage;

    // Entity to DTO
    public static DockerImageDTO fromEntity(DockerImage dockerImage) {
        if (dockerImage == null) return null;
        return new DockerImageDTO(
            dockerImage.getImageId(),
            dockerImage.getImageName(),
            dockerImage.getImageVersion(),
            dockerImage.getImageUrl(),
            dockerImage.getRamUsage()
        );
    }
    // DTO to Entity
    public static DockerImage toEntity(DockerImageDTO dockerImageDTO) {
        if (dockerImageDTO == null) return null;

        DockerImage dockerImage = new DockerImage();
        if (dockerImageDTO.getImageId() != null)
            dockerImage.setImageId(dockerImageDTO.getImageId());
        dockerImage.setImageName(dockerImageDTO.getImageName());
        dockerImage.setImageVersion(dockerImageDTO.getImageVersion());
        dockerImage.setImageUrl(dockerImageDTO.getImageUrl());
        dockerImage.setRamUsage(dockerImageDTO.getRamUsage());
        return dockerImage;
    }

    public void validateDTO(OperationType operationType) {
        switch (operationType) {
            case CREATE -> {
                if (imageUrl == null || imageName == null || imageVersion == null || ramUsage == null) {
                    throw new NullPointerException(
                        "For CREATE: imageName, imageVersion, imageUrl, ramUsage must NOT be Empty!");
                }
            }
            case READ, UPDATE, DELETE -> {
                boolean hasId = imageId != null;
                boolean hasUrl = imageUrl != null;
                boolean hasNameAndVersion = imageName != null && imageVersion != null;

                if (!hasId && !hasUrl && !hasNameAndVersion) {
                    throw new NullPointerException(
                        "For READ/UPDATE/DELETE: Provide EITHER imageId OR imageUrl OR both imageName AND imageVersion!");
                }
            }
        }
    }

}
