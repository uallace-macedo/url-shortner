package com.uallace.ziplink_core.modules.click;

import com.uallace.ziplink_core.modules.url.UrlEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Table(name = "clicks")
@Entity
@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ClickEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "url_id", nullable = false)
    private UrlEntity url;

    @Column
    private String referrer;

    @Column
    private String country;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;
}
