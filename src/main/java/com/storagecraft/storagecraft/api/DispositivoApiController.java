package com.storagecraft.storagecraft.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.storagecraft.storagecraft.model.DispositivoRedstone;
import com.storagecraft.storagecraft.service.DispositivoService;

@RestController
@RequestMapping("/api/dispositivos")
public class DispositivoApiController {

    private final DispositivoService dispositivoService;

    public DispositivoApiController(DispositivoService dispositivoService) {
        this.dispositivoService = dispositivoService;
    }

    @GetMapping
    public List<DispositivoRedstone> listar() {
        return dispositivoService.listar();
    }

    @PostMapping
    public ResponseEntity<DispositivoRedstone> crear(@RequestBody DispositivoRedstone dispositivo) {
        DispositivoRedstone guardado = dispositivoService.guardar(dispositivo);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}/alternar")
    public ResponseEntity<DispositivoRedstone> alternar(@PathVariable Integer id) {
        return dispositivoService.alternarSenal(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Integer id) {
        if (dispositivoService.eliminar(id)) {
            return ResponseEntity.ok(Map.of("mensaje", "Dispositivo eliminado."));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Dispositivo no encontrado."));
    }
}