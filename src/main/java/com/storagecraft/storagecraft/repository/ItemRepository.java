package com.storagecraft.storagecraft.repository;

import java.util.List;
import java.util.Optional;

import com.storagecraft.storagecraft.model.ItemInventario;

public interface ItemRepository {
    List<ItemInventario> findAll();
    Optional<ItemInventario> findById(Integer id);
    String adicionar(ItemInventario item, String usuario);
    boolean deleteById(Integer id);
}