package ru.xevgenx.persistence.jpa;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import ru.xevgenx.persistence.entity.ItemEntity;

import java.util.List;

@Repository
public interface ItemRepository extends CrudRepository<ItemEntity, Long> {
    List<ItemEntity> findByUserId(Long userId);
}
