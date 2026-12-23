package com.blogs.blog.tags.infrastructure.persistence.mapper;

import com.blogs.blog.tags.domain.model.Tag;
import com.blogs.blog.tags.infrastructure.persistence.entity.TagJpaEntity;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper chuyển đổi giữa TagJpaEntity (Infrastructure) và Tag (Domain).
 */
@Mapper(componentModel = "spring")
public interface TagPersistenceMapper {

    TagJpaEntity toEntity(Tag domain);

    default Tag toDomain(TagJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Tag(
                entity.getId(),
                entity.getName(),
                entity.getSlug(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
