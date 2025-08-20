package com.tejas.manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import com.tejas.manager.entity.DockerImage;

@Repository
public interface DockerImageRepository extends JpaRepository<DockerImage, Long> {

    boolean existsByImageUrl(String imageUrl);

    boolean existsByImageNameAndImageVersion(String imageName, String imageVersion);

    Optional<DockerImage> findByImageUrl(String imageUrl);

    Optional<DockerImage> findByImageNameAndImageVersion(String imageName, String imageVersion);

}
