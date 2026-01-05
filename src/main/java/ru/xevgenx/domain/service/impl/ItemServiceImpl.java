package ru.xevgenx.domain.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.xevgenx.domain.exception.ValidationException;
import ru.xevgenx.domain.model.Item;
import ru.xevgenx.domain.model.UrlMetadata;
import ru.xevgenx.domain.repo.ItemRepo;
import ru.xevgenx.domain.service.ItemService;
import ru.xevgenx.domain.util.UrlMetadataRetriever;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepo repo;
    private final UrlMetadataRetriever metadataRetriever;

    @Override
    public List<Item> getItems(Long userId) {
        validate(userId);
        return repo.findAll(userId);
    }

    @Override
    public Item addNewItem(Long userId, Item item) {
        validate(userId);
        validate(item);
        item.setUserId(userId);
        UrlMetadata metadata = metadataRetriever.retrieve(item.getNormalUrl());
        item.addMetadata(metadata);
        getItems(userId).stream().filter(i -> Objects.nonNull(i.getResolvedUrl()))
                .filter(i -> i.getResolvedUrl().equals(item.getResolvedUrl())).findAny()
                .ifPresent(i -> item.setId(i.getId()));
        return repo.create(item);
    }

    @Override
    public void deleteItem(Long userId, Long itemId) {
        validate(userId);
        validate(itemId);
        List<Item> userItems = getItems(userId);
        if (userItems.stream().map(Item::getId).anyMatch(id -> id.equals(itemId))) {
            repo.delete(itemId);
        }
    }

    private void validate(Long id) {
        if (Objects.isNull(id) || id < 0) {
            throw new ValidationException("Id is incorrect");
        }
    }

    private void validate(Item item) {
        if (Objects.isNull(item)) {
            throw new ValidationException("Item to be saved cannot be null");
        }
    }
}
