package ru.xevgenx.api.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.xevgenx.api.dto.UserDto;
import ru.xevgenx.api.mapper.UserDtoMapper;
import ru.xevgenx.domain.model.User;
import ru.xevgenx.domain.service.UserService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final UserDtoMapper mapper;

    @GetMapping
    public List<UserDto> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return mapper.toDtos(users);
    }

    @PostMapping
    public UserDto saveNewUser(@RequestBody UserDto user) {
        User userToBeSaved = mapper.toModel(user);
        User saveUser = userService.saveUser(userToBeSaved);
        return mapper.toDto(saveUser);
    }
}
