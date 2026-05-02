USE demo_videodna;

CREATE TABLE IF NOT EXISTS cloud_video_asset (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    asset_id VARCHAR(64) NOT NULL UNIQUE,
    tenant_id VARCHAR(64) NOT NULL,
    space_id VARCHAR(64) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_url VARCHAR(1024) NOT NULL,
    duration_seconds INT NOT NULL DEFAULT 0,
    size_bytes BIGINT NOT NULL DEFAULT 0,
    duplicate_score INT NOT NULL DEFAULT 0,
    duplicate_level VARCHAR(32) NOT NULL DEFAULT 'NONE',
    status VARCHAR(32) NOT NULL DEFAULT 'PROCESSING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_asset_tenant_space ON cloud_video_asset (tenant_id, space_id);

CREATE TABLE IF NOT EXISTS video_ai_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id VARCHAR(64) NOT NULL UNIQUE,
    asset_id VARCHAR(64) NOT NULL,
    task_type VARCHAR(32) NOT NULL,
    provider VARCHAR(64) NOT NULL,
    provider_job_id VARCHAR(128) NULL,
    status VARCHAR(32) NOT NULL,
    callback_payload TEXT NULL,
    fail_reason VARCHAR(512) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_task_asset_type ON video_ai_task (asset_id, task_type);

CREATE TABLE IF NOT EXISTS video_duplicate_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    asset_id VARCHAR(64) NOT NULL,
    matched_asset_id VARCHAR(64) NOT NULL,
    score INT NOT NULL,
    start_time_seconds INT NOT NULL DEFAULT 0,
    end_time_seconds INT NOT NULL DEFAULT 0,
    provider VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_duplicate_asset ON video_duplicate_result (asset_id, score);

CREATE TABLE IF NOT EXISTS video_ai_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    asset_id VARCHAR(64) NOT NULL,
    tag_type VARCHAR(32) NOT NULL,
    tag_name VARCHAR(128) NOT NULL,
    confidence DECIMAL(5,4) NOT NULL,
    source VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_tag_asset ON video_ai_tag (asset_id, tag_type);
