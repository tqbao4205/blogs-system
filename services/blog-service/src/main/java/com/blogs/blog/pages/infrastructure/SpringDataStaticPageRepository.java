package com.blogs.blog.pages.infrastructure;

import com.blogs.blog.pages.domain.StaticPage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataStaticPageRepository extends JpaRepository<StaticPageJpaEntity, UUID> {

    Optional<StaticPageJpaEntity> findBySlugAndStatus(String slug, StaticPage.Status status);

    List<StaticPageJpaEntity> findAllByStatusOrderByTitleAsc(StaticPage.Status status);

    List<StaticPageJpaEntity> findAllByOrderByUpdatedAtDesc();
}
