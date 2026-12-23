package com.blogs.blog.media.application.usecase;

import com.blogs.blog.media.application.port.MediaStoragePort;
import com.blogs.blog.media.application.query.MediaAssetResult;
import com.blogs.blog.media.domain.exception.MediaNotFoundException;
import com.blogs.blog.media.domain.model.MediaAsset;
import com.blogs.blog.media.domain.repository.MediaAssetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MediaUseCasesTest {

    @Mock
    private MediaStoragePort mediaStoragePort;
    @Mock
    private MediaAssetRepository mediaAssetRepository;

    @InjectMocks
    private UploadMediaUseCase uploadMediaUseCase;
    @InjectMocks
    private ListMediaUseCase listMediaUseCase;
    @InjectMocks
    private DeleteMediaUseCase deleteMediaUseCase;

    private final UUID uploaderId = UUID.randomUUID();

    @Test
    void uploadListDelete_shouldWorkEndToEnd() {
        byte[] bytes = new byte[]{1, 2, 3, 4};
        when(mediaStoragePort.upload(anyString(), eq(bytes), eq("image/png")))
                .thenReturn("http://localhost:9000/blogs-media/media/2026/12/test.png");
        when(mediaAssetRepository.save(any(MediaAsset.class))).thenAnswer(inv -> inv.getArgument(0));

        MediaAssetResult uploaded = uploadMediaUseCase.execute(uploaderId, "test.png", "image/png", bytes, "alt");
        assertThat(uploaded.url()).contains("test.png");

        MediaAsset asset = new MediaAsset(uploaded.id(), uploaderId, null, "test.png", "media/2026/12/test.png", uploaded.url(), "image/png", 4, "alt", Instant.now());
        when(mediaAssetRepository.findAll("te", 1, 100)).thenReturn(List.of(asset));
        assertThat(listMediaUseCase.execute(" te ", 0, 200)).hasSize(1);

        when(mediaAssetRepository.findById(asset.getId())).thenReturn(Optional.of(asset));
        deleteMediaUseCase.execute(asset.getId());
        verify(mediaStoragePort).delete("media/2026/12/test.png");
        verify(mediaAssetRepository).deleteById(asset.getId());

        UUID missing = UUID.randomUUID();
        when(mediaAssetRepository.findById(missing)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> deleteMediaUseCase.execute(missing))
                .isInstanceOf(MediaNotFoundException.class);
    }

    @Test
    void upload_shouldRejectInvalidInputs() {
        assertThatThrownBy(() -> uploadMediaUseCase.execute(uploaderId, "a.png", "image/png", new byte[0], null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> uploadMediaUseCase.execute(uploaderId, "a.svg", "image/svg+xml", new byte[]{1}, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
