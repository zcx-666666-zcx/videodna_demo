package com.shangbian.demo_videodna.repository;

import com.shangbian.demo_videodna.domain.TaskType;
import com.shangbian.demo_videodna.domain.VideoAiTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VideoAiTaskRepository extends JpaRepository<VideoAiTaskEntity, Long> {
    Optional<VideoAiTaskEntity> findByTaskId(String taskId);

    Optional<VideoAiTaskEntity> findByAssetIdAndTaskType(String assetId, TaskType taskType);

    List<VideoAiTaskEntity> findByAssetId(String assetId);

    Optional<VideoAiTaskEntity> findByProviderJobId(String providerJobId);
}
