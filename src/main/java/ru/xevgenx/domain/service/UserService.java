package ru.xevgenx.domain.service;

import ru.xevgenx.domain.model.User;

import java.util.List;

public interface UserService {
    List<User> getAllUsers();
    User saveUser(User user);
}
