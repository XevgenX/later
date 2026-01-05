package ru.xevgenx.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "normal_url", nullable = false)
    private String normalUrl;

    @Column(name = "resolved_url", nullable = false)
    private String resolvedUrl;

    @Column(name = "mime_type", nullable = false)
    private String mimeType;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "has_image", nullable = false)
    private boolean hasImage;

    @Column(name = "has_video", nullable = false)
    private boolean hasVideo;

    @Column(name = "date_resolved", nullable = false)
    private Instant dateResolved;
}
