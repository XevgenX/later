package ru.xevgenx.domain.util;

import ru.xevgenx.domain.model.UrlMetadata;

public interface UrlMetadataRetriever {
    UrlMetadata retrieve(String urlString);
}
