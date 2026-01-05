package ru.xevgenx.api.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record ItemDto(Long id, Long userId,
                      String normalUrl, String resolvedUrl,
                      String mimeType, String title,
                      boolean hasImage, boolean hasVideo,
                      Instant dateResolved) {
}
