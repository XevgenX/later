package ru.xevgenx.api.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.xevgenx.api.dto.ItemDto;
import ru.xevgenx.api.dto.NewItemDto;
import ru.xevgenx.api.mapper.ItemDtoMapper;
import ru.xevgenx.domain.model.Item;
import ru.xevgenx.domain.service.ItemService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/items")
public class ItemController {
    private final ItemService service;
    private final ItemDtoMapper mapper;

    @GetMapping
    public List<ItemDto> get(@RequestHeader("X-Later-User-Id") long userId) {
        List<Item> items = service.getItems(userId);
        return mapper.toDtos(items);
    }

    @PostMapping
    public ItemDto add(@RequestHeader("X-Later-User-Id") Long userId,
                          @RequestBody NewItemDto dto) {
        Item item = mapper.toModel(dto);
        Item added = service.addNewItem(userId, item);
        return mapper.toDto(added);
    }

    @DeleteMapping("/{itemId}")
    public void deleteItem(@RequestHeader("X-Later-User-Id") long userId,
                           @PathVariable long itemId) {
        service.deleteItem(userId, itemId);
    }
}
