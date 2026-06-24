package com.donatrack.serviciologistica.dtos.delivery;

public record DeliveryDto(
    String deliveryCode,
    Double latitude,
    Double longitude,
    String address,
    Double weightKg,
    Double volumeM3
) {}
