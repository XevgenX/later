package ru.xevgenx.persistence.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.xevgenx.domain.model.User;
import ru.xevgenx.domain.repo.UserRepo;
import ru.xevgenx.persistence.entity.UserEntity;
import ru.xevgenx.persistence.jpa.UserRepository;
import ru.xevgenx.persistence.mapper.UserEntityMapper;

import java.util.List;

@Component
@RequiredArgsConstructor
public class UserDao implements UserRepo {
    private final UserRepository repository;
    private final UserEntityMapper mapper;

    @Override
    public List<User> findAll() {
        List<UserEntity> entities = repository.findAll();
        return mapper.toModelList(entities);
    }

    @Override
    public User save(User user) {
        UserEntity entity = mapper.toEntity(user);
        UserEntity saved = repository.save(entity);
        return mapper.toModel(saved);
    }
}
