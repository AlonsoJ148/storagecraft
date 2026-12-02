package com.storagecraft.storagecraft.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.storagecraft.storagecraft.model.TransaccionInventario;
import com.storagecraft.storagecraft.repository.TransaccionRepository;

@Service
public class TransaccionService {

    private final TransaccionRepository repository;

    public TransaccionService(TransaccionRepository repository) {
        this.repository = repository;
    }

    public List<TransaccionInventario> listar() {
        return repository.findAll();
    }

    public void registrar(String jugador, String itemNombre, String tipoOperacion, int cantidad) {
        repository.save(new TransaccionInventario(null, jugador, itemNombre, tipoOperacion, cantidad, LocalDateTime.now()));
    }
}