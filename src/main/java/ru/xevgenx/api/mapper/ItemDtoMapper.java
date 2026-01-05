package ru.xevgenx.api.mapper;

import org.springframework.stereotype.Component;
import ru.xevgenx.api.dto.ItemDto;
import ru.xevgenx.api.dto.NewItemDto;
import ru.xevgenx.domain.model.Item;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ItemDtoMapper {
    public Item toModel(NewItemDto dto) {
        if (dto == null) {
            return null;
        }

        return Item.builder()
                .normalUrl(dto.url())
                .build();
    }

    public ItemDto toDto(Item model) {
        if (model == null) {
            return null;
        }

        return ItemDto.builder()
                .id(model.getId())
                .userId(model.getUserId())
                .normalUrl(model.getNormalUrl())
                .resolvedUrl(model.getResolvedUrl())
                .mimeType(model.getMimeType())
                .title(model.getTitle())
                .hasImage(model.isHasImage())
                .hasVideo(model.isHasVideo())
                .dateResolved(model.getDateResolved())
                .build();
    }

    public List<ItemDto> toDtos(List<Item> dtos) {
        if (dtos == null) {
            return null;
        }

        return dtos.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
