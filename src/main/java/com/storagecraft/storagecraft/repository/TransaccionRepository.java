package com.storagecraft.storagecraft.repository;

import java.util.List;

import com.storagecraft.storagecraft.model.TransaccionInventario;

public interface TransaccionRepository {
    List<TransaccionInventario> findAll();
    TransaccionInventario save(TransaccionInventario transaccion);
}