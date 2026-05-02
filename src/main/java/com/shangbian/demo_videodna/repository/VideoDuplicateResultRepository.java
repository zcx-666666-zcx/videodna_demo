package com.shangbian.demo_videodna.repository;

import com.shangbian.demo_videodna.domain.VideoDuplicateResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideoDuplicateResultRepository extends JpaRepository<VideoDuplicateResultEntity, Long> {
    List<VideoDuplicateResultEntity> findByAssetIdOrderByScoreDesc(String assetId);

    void deleteByAssetId(String assetId);
}
