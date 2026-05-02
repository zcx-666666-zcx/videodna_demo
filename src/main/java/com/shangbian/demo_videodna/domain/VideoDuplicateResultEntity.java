package com.shangbian.demo_videodna.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "video_duplicate_result")
public class VideoDuplicateResultEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String assetId;

    @Column(nullable = false, length = 64)
    private String matchedAssetId;

    @Column(nullable = false)
    private Integer score;

    @Column(nullable = false)
    private Integer startTimeSeconds;

    @Column(nullable = false)
    private Integer endTimeSeconds;

    @Column(nullable = false, length = 64)
    private String provider;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
