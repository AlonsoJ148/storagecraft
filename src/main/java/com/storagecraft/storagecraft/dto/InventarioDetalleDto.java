package com.storagecraft.storagecraft.dto;

public record InventarioDetalleDto(
        Integer id,
        String itemNombre,
        String categoria,
        String almacen,
        String seccion,
        String cofre,
        int cantidad,
        double porcentajeOcupacion,
        String estadoCapacidad
) {}