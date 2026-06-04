package com.uallace.ziplink_core.modules.url;

import io.lettuce.core.dynamic.annotation.Param;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UrlRepository extends JpaRepository<UrlEntity, UUID> {
    @Query(value =
            "INSERT INTO urls (id, url, slug, identifier, max_click_count, created_at, last_clicked_at, user_id) " +
            "VALUES (:id, :url, :slug, :identifier, :maxClickCount, NOW(), NOW(), :userId) " +
            "ON CONFLICT (slug) DO NOTHING " +
            "RETURNING id", nativeQuery = true
    )
    Optional<UUID> create(
            @Param("id") UUID id,
            @Param("url") String url,
            @Param("slug") String slug,
            @Param("identifier") String identifier,
            @Param("maxClickCount") Integer maxClickCount,
            @Param("userId") UUID userId
    );

    boolean existsByIdentifierAndUserId(String identifier, UUID userId);
    List<UrlEntity> findAllByUserId(UUID userId);
    Optional<UrlEntity> findByIdAndUserId(UUID urlId, UUID userId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM urls u WHERE :limit > u.last_clicked_at", nativeQuery = true)
    int deleteUrlsInactivedAbove30Days(@Param("limit") OffsetDateTime limit);
}
