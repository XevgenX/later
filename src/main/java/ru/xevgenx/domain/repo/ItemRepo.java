package ru.xevgenx.domain.repo;

import ru.xevgenx.domain.model.Item;

import java.util.List;

public interface ItemRepo {
    List<Item> findAll(Long userId);
    Item create(Item item);
    void delete(Long itemId);
}
