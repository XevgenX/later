package ru.xevgenx.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private LocalDateTime registrationDate = LocalDateTime.now();

    private UserState state;
}
