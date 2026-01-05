package ru.xevgenx.persistence.mapper;

import org.springframework.stereotype.Component;
import ru.xevgenx.domain.model.User;
import ru.xevgenx.persistence.entity.UserEntity;

import java.util.List;

@Component
public class UserEntityMapper {

    public User toModel(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        return User.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .registrationDate(entity.getRegistrationDate())
                .state(entity.getState())
                .build();
    }

    public UserEntity toEntity(User domain) {
        if (domain == null) {
            return null;
        }

        return UserEntity.builder()
                .id(domain.getId())
                .firstName(domain.getFirstName())
                .lastName(domain.getLastName())
                .email(domain.getEmail())
                .registrationDate(domain.getRegistrationDate())
                .state(domain.getState())
                .build();
    }

    public List<User> toModelList(List<UserEntity> entities) {
        if (entities == null) {
            return List.of();
        }

        return entities.stream()
                .map(this::toModel)
                .collect(java.util.stream.Collectors.toList());
    }
}
