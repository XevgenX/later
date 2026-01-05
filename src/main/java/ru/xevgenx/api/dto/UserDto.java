package ru.xevgenx.api.dto;

import lombok.Builder;

@Builder
public record UserDto(Long id,
                      String firstName,
                      String lastName,
                      String email,
                      String registrationDate,
                      String state) {}