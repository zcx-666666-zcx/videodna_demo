package com.shangbian.demo_videodna.repository;

import com.shangbian.demo_videodna.domain.CloudVideoAssetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CloudVideoAssetRepository extends JpaRepository<CloudVideoAssetEntity, Long> {
    Optional<CloudVideoAssetEntity> findByAssetId(String assetId);

    List<CloudVideoAssetEntity> findByTenantIdAndSpaceId(String tenantId, String spaceId);
}
