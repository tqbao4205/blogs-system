package com.blogs.blog.media;

import com.blogs.blog.media.application.query.MediaAssetResult;
import com.blogs.blog.media.application.usecase.DeleteMediaUseCase;
import com.blogs.blog.media.application.usecase.ListMediaUseCase;
import com.blogs.blog.media.application.usecase.UploadMediaUseCase;
import com.blogs.blog.media.domain.model.MediaAsset;
import com.blogs.blog.media.infrastructure.persistence.adapter.MediaAssetRepositoryAdapter;
import com.blogs.blog.media.infrastructure.persistence.entity.MediaAssetJpaEntity;
import com.blogs.blog.media.infrastructure.persistence.repository.SpringDataMediaAssetRepository;
import com.blogs.blog.media.infrastructure.storage.MinioMediaStorageAdapter;
import com.blogs.blog.media.interfaces.rest.AdminMediaController;
import com.blogs.common.storage.ObjectStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MediaInfraAndControllerTest {

    @Mock private SpringDataMediaAssetRepository repository;
    @Mock private ObjectStorageService objectStorageService;
    @Mock private UploadMediaUseCase uploadMediaUseCase;
    @Mock private ListMediaUseCase listMediaUseCase;
    @Mock private DeleteMediaUseCase deleteMediaUseCase;

    private final Instant now = Instant.parse("2026-12-23T00:00:00Z");
    private final UUID uploaderId = UUID.randomUUID();

    @Test
    void repositoryAndStorageAdapters_shouldWork() {
        MediaAsset asset = MediaAsset.create(uploaderId, "a.png", "media/a.png", "http://minio/a.png", "image/png", 10, null, now);
        MediaAssetJpaEntity entity = new MediaAssetJpaEntity(asset.getId(), uploaderId, null, "a.png", "media/a.png", "http://minio/a.png", "image/png", 10, null, now);

        when(repository.save(any())).thenReturn(entity);
        when(repository.findById(asset.getId())).thenReturn(Optional.of(entity));
        when(repository.findAllFiltered("", PageRequest.of(0, 10))).thenReturn(List.of(entity));

        MediaAssetRepositoryAdapter adapter = new MediaAssetRepositoryAdapter(repository);
        assertThat(adapter.save(asset).getFileName()).isEqualTo("a.png");
        assertThat(adapter.findById(asset.getId())).isPresent();
        assertThat(adapter.findAll(null, 1, 10)).hasSize(1);
        adapter.deleteById(asset.getId());
        verify(repository).deleteById(asset.getId());

        when(objectStorageService.upload(eq("media/a.png"), any(), eq("image/png"), eq(3L)))
                .thenReturn("http://minio/a.png");
        MinioMediaStorageAdapter storage = new MinioMediaStorageAdapter(objectStorageService);
        assertThat(storage.upload("media/a.png", new byte[]{1, 2, 3}, "image/png")).isEqualTo("http://minio/a.png");
        storage.delete("media/a.png");
        verify(objectStorageService).delete("media/a.png");
    }

    @Test
    void adminMediaController_shouldHandleUploadListDelete() throws Exception {
        UUID id = UUID.randomUUID();
        MediaAssetResult result = new MediaAssetResult(id, uploaderId, "a.png", "http://minio/a.png", "image/png", 3L, "alt", now);
        Jwt jwt = Jwt.withTokenValue("tok").header("alg", "none").subject(uploaderId.toString()).build();
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[]{1, 2, 3});

        when(uploadMediaUseCase.execute(eq(uploaderId), isNull(), eq("a.png"), eq("image/png"), any(), eq("alt"))).thenReturn(result);
        when(listMediaUseCase.execute("", 1, 24)).thenReturn(List.of(result));

        AdminMediaController controller = new AdminMediaController(uploadMediaUseCase, listMediaUseCase, deleteMediaUseCase);
        assertThat(controller.upload(jwt, file, "alt", null).getStatusCode().value()).isEqualTo(201);
        assertThat(controller.list("", 1, 24).getStatusCode().value()).isEqualTo(200);
        assertThat(controller.delete(id).getStatusCode().value()).isEqualTo(200);
        verify(deleteMediaUseCase).execute(id);
    }
}
