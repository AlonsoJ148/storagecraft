package com.storagecraft.storagecraft.api;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.storagecraft.storagecraft.service.MojangService;

@RestController
@RequestMapping("/api/mojang")
public class MojangApiController {

    private final MojangService mojangService;

    public MojangApiController(MojangService mojangService) {
        this.mojangService = mojangService;
    }

    @GetMapping("/{username}")
    public ResponseEntity<?> buscarJugador(@PathVariable String username) {
        return mojangService.buscarPerfilPorUsername(username)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Jugador '" + username + "' no encontrado en Mojang.")));
    }
}