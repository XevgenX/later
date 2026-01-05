package ru.xevgenx.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Item {
    private Long id;
    private Long userId;
    private String normalUrl;
    private String resolvedUrl;
    private String mimeType;
    private String title;
    private boolean hasImage;
    private boolean hasVideo;
    private Instant dateResolved;

    public void addMetadata(UrlMetadata metadata) {
        normalUrl = metadata.getNormalUrl();
        resolvedUrl = metadata.getResolvedUrl();
        mimeType = metadata.getMimeType();
        title = metadata.getTitle();
        hasImage = metadata.isHasImage();
        hasVideo = metadata.isHasVideo();
        dateResolved = metadata.getDateResolved();
    }
}
