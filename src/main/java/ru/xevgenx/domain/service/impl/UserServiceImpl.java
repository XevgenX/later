package ru.xevgenx.domain.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.xevgenx.domain.exception.ValidationException;
import ru.xevgenx.domain.model.User;
import ru.xevgenx.domain.repo.UserRepo;
import ru.xevgenx.domain.service.UserService;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepo repo;

    @Override
    public List<User> getAllUsers() {
        return repo.findAll();
    }

    @Override
    public User saveUser(User user) {
        validate(user);
        return repo.save(user);
    }

    private void validate(User user) {
        if (Objects.isNull(user)) {
            throw new ValidationException("User cannot be null");
        }
    }
}
