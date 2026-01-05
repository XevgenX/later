package ru.xevgenx.domain.repo;

import ru.xevgenx.domain.model.User;

import java.util.List;

public interface UserRepo {
    List<User> findAll();
    User save(User user);
}
