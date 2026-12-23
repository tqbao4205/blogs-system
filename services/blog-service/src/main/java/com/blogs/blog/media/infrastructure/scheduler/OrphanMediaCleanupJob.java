package com.blogs.blog.media.infrastructure.scheduler;

import com.blogs.blog.media.application.port.MediaStoragePort;
import com.blogs.blog.media.infrastructure.persistence.entity.MediaAssetJpaEntity;
import com.blogs.blog.media.infrastructure.persistence.repository.SpringDataMediaAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Job nền tự động dọn dẹp ảnh mồ côi trên MinIO và DB (chạy mỗi 6 giờ).
 * Chỉ xóa ảnh có post_id = NULL, cũ hơn 24 giờ và không còn được tham chiếu bởi bất kỳ Post/Page nào.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrphanMediaCleanupJob {

    private final SpringDataMediaAssetRepository mediaAssetRepository;
    private final MediaStoragePort mediaStoragePort;

    @Scheduled(fixedDelayString = "${app.media.orphan-cleanup-delay-ms:21600000}")
    public void cleanupOrphanMedia() {
        Instant cutoff = Instant.now().minus(Duration.ofHours(24));
        List<MediaAssetJpaEntity> orphans = mediaAssetRepository.findOrphanAssets(cutoff);
        for (MediaAssetJpaEntity asset : orphans) {
            try {
                mediaStoragePort.delete(asset.getObjectKey());
                mediaAssetRepository.deleteById(asset.getId());
                log.info("Deleted orphan media asset id={} key={}", asset.getId(), asset.getObjectKey());
            } catch (Exception e) {
                log.error("Failed to delete orphan media asset id={}", asset.getId(), e);
            }
        }
    }
}
