package com.donatrack.serviciologistica.dtos.delivery;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public record DeliveryDto(
    String deliveryCode,
    Double latitude,
    Double longitude,
    String address,
    @JsonProperty("WeightKg") @JsonAlias("weightKg") Double weightKg,
    @JsonProperty("VolumeM3") @JsonAlias("volumeM3") Double volumeM3
) {}

