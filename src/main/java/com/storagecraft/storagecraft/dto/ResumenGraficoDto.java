package com.storagecraft.storagecraft.dto;

import java.util.List;

public record ResumenGraficoDto(
        List<String> etiquetas,
        List<Integer> valores
) {}