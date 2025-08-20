package com.tejas.manager.entity;

import lombok.*;
import jakarta.persistence.*;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "docker_images")
public class DockerImage {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="image_id")
    private Long imageId;

    @Column(name="image_name", nullable=false)
    private String imageName;

    @Column(name="image_version", nullable=false)
    private String imageVersion;

    @Column(name="image_url", nullable=false, unique=true)
    private String imageUrl;

    @Column(name="ram_usage", nullable=false)
    private String ramUsage;
}
