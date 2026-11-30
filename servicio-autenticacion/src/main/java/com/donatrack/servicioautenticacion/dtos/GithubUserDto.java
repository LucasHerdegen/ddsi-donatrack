package com.donatrack.servicioautenticacion.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GithubUserDto(
    String login,
    String name,
    String email,
    @JsonProperty("avatar_url") String avatarUrl
) {}

