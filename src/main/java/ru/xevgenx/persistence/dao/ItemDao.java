package ru.xevgenx.persistence.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.xevgenx.domain.model.Item;
import ru.xevgenx.domain.repo.ItemRepo;
import ru.xevgenx.persistence.entity.ItemEntity;
import ru.xevgenx.persistence.jpa.ItemRepository;
import ru.xevgenx.persistence.mapper.ItemEntityMapper;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ItemDao implements ItemRepo {
    private final ItemRepository repository;
    private final ItemEntityMapper mapper;

    @Override
    public List<Item> findAll(Long userId) {
        List<ItemEntity> items = repository.findByUserId(userId);
        return mapper.toModelList(items);
    }

    @Override
    public Item create(Item item) {
        ItemEntity entity = mapper.toEntity(item);
        ItemEntity saved = repository.save(entity);
        return mapper.toModel(saved);
    }

    @Override
    public void delete(Long itemId) {
        repository.deleteById(itemId);
    }
}
