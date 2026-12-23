package com.blogs.blog.media.application.usecase;

import com.blogs.blog.media.application.query.MediaAssetResult;
import com.blogs.blog.media.domain.repository.MediaAssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * UC-53: Xem & tìm kiếm thư viện Media (mới nhất trước).
 */
@Service
@RequiredArgsConstructor
public class ListMediaUseCase {

    private final MediaAssetRepository mediaAssetRepository;

    @Transactional(readOnly = true)
    public List<MediaAssetResult> execute(String query, int page, int limit) {
        int safePage = Math.max(page, 1);
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        String safeQuery = query == null ? "" : query.trim();

        return mediaAssetRepository.findAll(safeQuery, safePage, safeLimit)
                .stream()
                .map(MediaAssetResult::from)
                .toList();
    }
}
