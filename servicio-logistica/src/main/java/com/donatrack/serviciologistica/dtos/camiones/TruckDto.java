package com.donatrack.serviciologistica.dtos.camiones;

public record TruckDto(
    String truckId,
    Double weightCapacityKg,
    Double volumeCapacityM3
) {}