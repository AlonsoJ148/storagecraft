package com.storagecraft.storagecraft.repository;

import java.util.List;
import java.util.Optional;

import com.storagecraft.storagecraft.model.DispositivoRedstone;

public interface DispositivoRepository {
    List<DispositivoRedstone> findAll();
    Optional<DispositivoRedstone> findById(Integer id);
    DispositivoRedstone save(DispositivoRedstone dispositivo);
    boolean deleteById(Integer id);
}