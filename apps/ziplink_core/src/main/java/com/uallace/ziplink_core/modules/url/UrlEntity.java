package com.uallace.ziplink_core.modules.url;

import com.uallace.ziplink_core.modules.click.ClickEntity;
import com.uallace.ziplink_core.modules.user.model.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Table(name = "urls")
@Entity
@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UrlEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private String identifier;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(name = "click_count")
    private int clickCount;

    @Column(name = "max_click_count")
    private Integer maxClickCount;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "last_clicked_at")
    private OffsetDateTime lastClickedAt;

    @OneToMany(mappedBy = "url", fetch = FetchType.LAZY)
    private List<ClickEntity> clicks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
}
