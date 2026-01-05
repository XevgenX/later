package ru.xevgenx.persistence.mapper;

import org.springframework.stereotype.Component;
import ru.xevgenx.domain.model.Item;
import ru.xevgenx.persistence.entity.ItemEntity;

import java.util.List;

@Component
public class ItemEntityMapper {

    public Item toModel(ItemEntity entity) {
        if (entity == null) {
            return null;
        }
        return Item.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .normalUrl(entity.getNormalUrl())
                .resolvedUrl(entity.getResolvedUrl())
                .mimeType(entity.getMimeType())
                .title(entity.getTitle())
                .hasImage(entity.isHasImage())
                .hasVideo(entity.isHasVideo())
                .dateResolved(entity.getDateResolved())
                .build();
    }

    public ItemEntity toEntity(Item domain) {
        if (domain == null) {
            return null;
        }

        return ItemEntity.builder()
                .id(domain.getId())
                .userId(domain.getUserId())
                .normalUrl(domain.getNormalUrl())
                .resolvedUrl(domain.getResolvedUrl())
                .mimeType(domain.getMimeType())
                .title(domain.getTitle())
                .hasImage(domain.isHasImage())
                .hasVideo(domain.isHasVideo())
                .dateResolved(domain.getDateResolved())
                .build();
    }

    public List<Item> toModelList(List<ItemEntity> entities) {
        if (entities == null) {
            return List.of();
        }

        return entities.stream()
                .map(this::toModel)
                .collect(java.util.stream.Collectors.toList());
    }
}
