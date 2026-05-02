package com.shangbian.demo_videodna.repository;

import com.shangbian.demo_videodna.domain.VideoAiTagEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideoAiTagRepository extends JpaRepository<VideoAiTagEntity, Long> {
    List<VideoAiTagEntity> findByAssetId(String assetId);

    List<VideoAiTagEntity> findByAssetIdAndSourceIgnoreCase(String assetId, String source);

    void deleteByAssetId(String assetId);
}
