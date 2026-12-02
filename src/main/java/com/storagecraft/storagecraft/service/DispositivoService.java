package com.storagecraft.storagecraft.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.storagecraft.storagecraft.model.DispositivoRedstone;
import com.storagecraft.storagecraft.repository.DispositivoRepository;

@Service
public class DispositivoService {

    private final DispositivoRepository repository;

    public DispositivoService(DispositivoRepository repository) {
        this.repository = repository;
    }

    public List<DispositivoRedstone> listar() {
        return repository.findAll();
    }

    public DispositivoRedstone guardar(DispositivoRedstone dispositivo) {
        if (dispositivo.getEstado() == null || dispositivo.getEstado().isBlank()) {
            dispositivo.setEstado("INACTIVO");
        }
        return repository.save(dispositivo);
    }

    public Optional<DispositivoRedstone> alternarSenal(Integer id) {
        Optional<DispositivoRedstone> opt = repository.findById(id);
        opt.ifPresent(d -> {
            d.setEstado("ACTIVO".equalsIgnoreCase(d.getEstado()) ? "INACTIVO" : "ACTIVO");
            repository.save(d);
        });
        return opt;
    }

    public boolean eliminar(Integer id) {
        return repository.deleteById(id);
    }
}