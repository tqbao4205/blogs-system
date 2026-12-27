package com.blogs.blog.settings;

import com.blogs.blog.settings.application.usecase.GetSiteSettingsUseCase;
import com.blogs.blog.settings.application.usecase.UpdateNavigationUseCase;
import com.blogs.blog.settings.application.usecase.UpdateSiteSettingsUseCase;
import com.blogs.blog.settings.domain.model.NavigationItem;
import com.blogs.blog.settings.domain.model.SiteSettings;
import com.blogs.blog.settings.domain.repository.SiteSettingsRepository;
import com.blogs.blog.settings.infrastructure.persistence.JdbcSiteSettingsRepositoryAdapter;
import com.blogs.blog.settings.interfaces.rest.AdminSiteSettingsController;
import com.blogs.blog.settings.interfaces.rest.SiteSettingsController;
import com.blogs.blog.settings.interfaces.rest.dto.UpdateNavigationRequest;
import com.blogs.blog.settings.interfaces.rest.dto.UpdateSiteSettingsRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SiteSettingsDomainAndUseCasesTest {

    @Mock private SiteSettingsRepository repository;
    @Mock private JdbcTemplate jdbcTemplate;
    @Mock private StringRedisTemplate redisTemplate;
    @Mock private ValueOperations<String, String> valueOperations;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void navigationItemAndSiteSettings_validateInputs() {
        NavigationItem ok = new NavigationItem("Home", "/", false);
        assertThat(ok.label()).isEqualTo("Home");

        assertThatThrownBy(() -> new NavigationItem("", "/", false))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new NavigationItem("Bad", "javascript:alert(1)", false))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new NavigationItem("Bad", "data:text/html,x", false))
                .isInstanceOf(IllegalArgumentException.class);

        SiteSettings defaults = SiteSettings.defaults();
        assertThat(defaults.getSiteTitle()).isEqualTo("Blogs System");

        SiteSettings updated = defaults.updateGeneral(
                "My Ghost Blog", "Desc", "https://cdn.example.com/logo.png", "",
                "#ff1a75", "UTC", "Footer", false
        );
        assertThat(updated.getAccentColor()).isEqualTo("#FF1A75");
        assertThat(updated.isCommentsEnabled()).isFalse();
        assertThat(updated.getCoverImageUrl()).isNull();

        assertThatThrownBy(() -> defaults.updateGeneral(
                "Valid", "Desc", "javascript:evil()", null, "#15171A", "UTC", "F", true
        )).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> defaults.updateGeneral(
                "Valid", "Desc", null, null, "not-hex", "UTC", "F", true
        )).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> defaults.updateGeneral(
                "Valid", "Desc", null, null, "#15171A", "Invalid/TZ", "F", true
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void useCasesAndControllers_cacheEvictAndDelegate() {
        SiteSettings defaults = SiteSettings.defaults();
        GetSiteSettingsUseCase getUseCase = new GetSiteSettingsUseCase(repository, redisTemplate, objectMapper);
        UpdateSiteSettingsUseCase updateGeneral = new UpdateSiteSettingsUseCase(repository, getUseCase);
        UpdateNavigationUseCase updateNav = new UpdateNavigationUseCase(repository, getUseCase);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(GetSiteSettingsUseCase.CACHE_KEY)).thenReturn(null);
        when(repository.get()).thenReturn(defaults);
        when(repository.save(any(SiteSettings.class))).thenAnswer(inv -> inv.getArgument(0));

        SiteSettingsController publicController = new SiteSettingsController(getUseCase);
        assertThat(publicController.getPublicSettings().getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(valueOperations).set(anyString(), anyString(), any());

        AdminSiteSettingsController adminController = new AdminSiteSettingsController(updateGeneral, updateNav);
        var genResp = adminController.updateGeneral(new UpdateSiteSettingsRequest(
                "New Title", "New Desc", null, null, "#FF1A75", "UTC", "Footer", true
        ));
        assertThat(genResp.getBody().data().accentColor()).isEqualTo("#FF1A75");

        var navResp = adminController.updateNavigation(new UpdateNavigationRequest(
                List.of(new NavigationItem("Docs", "https://example.com", true)),
                List.of(new NavigationItem("Privacy", "/pages/privacy", false))
        ));
        assertThat(navResp.getBody().data().primaryNavigation()).hasSize(1);
    }

    @Test
    @SuppressWarnings("unchecked")
    void jdbcAdapterAndCacheFallback_workCorrectly() throws Exception {
        JdbcSiteSettingsRepositoryAdapter adapter = new JdbcSiteSettingsRepositoryAdapter(jdbcTemplate, objectMapper);
        ResultSet rs = mock(ResultSet.class);
        when(rs.getString("site_title")).thenReturn("Mapped Site");
        when(rs.getString("site_description")).thenReturn("Mapped Desc");
        when(rs.getString("logo_url")).thenReturn(null);
        when(rs.getString("cover_image_url")).thenReturn(null);
        when(rs.getString("accent_color")).thenReturn("#FF1A75");
        when(rs.getString("timezone")).thenReturn("UTC");
        when(rs.getString("footer_text")).thenReturn("Footer");
        when(rs.getBoolean("comments_enabled")).thenReturn(true);
        when(rs.getString("primary_navigation")).thenReturn("[{\"label\":\"Home\",\"url\":\"/\",\"openInNewTab\":false}]");
        when(rs.getString("secondary_navigation")).thenReturn("");
        when(rs.getTimestamp("updated_at")).thenReturn(Timestamp.from(Instant.now()));

        when(jdbcTemplate.query(anyString(), any(RowMapper.class))).thenAnswer(inv -> {
            RowMapper<SiteSettings> rm = inv.getArgument(1);
            return List.of(rm.mapRow(rs, 0));
        });

        SiteSettings loaded = adapter.get();
        assertThat(loaded.getSiteTitle()).isEqualTo("Mapped Site");
        assertThat(loaded.getPrimaryNavigation()).hasSize(1);
        assertThat(loaded.getSecondaryNavigation()).isEmpty();

        adapter.save(loaded);
        verify(jdbcTemplate).update(anyString(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        // Redis failure fail-open on GetSiteSettingsUseCase
        GetSiteSettingsUseCase getUseCase = new GetSiteSettingsUseCase(repository, redisTemplate, objectMapper);
        when(redisTemplate.opsForValue()).thenThrow(new RuntimeException("Redis down"));
        when(repository.get()).thenReturn(SiteSettings.defaults());
        assertThat(getUseCase.execute().getSiteTitle()).isEqualTo("Blogs System");
        getUseCase.evictCache();
    }
}
