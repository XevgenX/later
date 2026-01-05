package ru.xevgenx.api.mapper;

import org.springframework.stereotype.Component;
import ru.xevgenx.api.dto.UserDto;
import ru.xevgenx.domain.model.User;
import ru.xevgenx.domain.model.UserState;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserDtoMapper {
    private static final DateTimeFormatter FORMATTER
            = DateTimeFormatter.ofPattern("yyyy.MM.dd, HH.mm.ss");

    public User toModel(UserDto userDto) {
        if (userDto == null) {
            return null;
        }

        return User.builder()
                .id(userDto.id())
                .firstName(userDto.firstName())
                .lastName(userDto.lastName())
                .email(userDto.email())
                .registrationDate(LocalDateTime.now())
                .state(UserState.valueOf(userDto.state()))
                .build();
    }

    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }

        return UserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .registrationDate(user.getRegistrationDate().format(FORMATTER))
                .state(user.getState().name())
                .build();
    }

    public List<UserDto> toDtos(List<User> users) {
        if (users == null) {
            return null;
        }

        return users.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
