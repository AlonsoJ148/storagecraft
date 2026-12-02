package com.storagecraft.storagecraft.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.storagecraft.storagecraft.dto.MojangProfileDto;
import com.storagecraft.storagecraft.service.MojangService;

@Controller
public class DashboardController {

    private final MojangService mojangService;

    public DashboardController(MojangService mojangService) {
        this.mojangService = mojangService;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String usernameMojang, Model model) {
        if (usernameMojang != null && !usernameMojang.isBlank()) {
            Optional<MojangProfileDto> perfil = mojangService.buscarPerfilPorUsername(usernameMojang);
            if (perfil.isPresent()) {
                model.addAttribute("perfilMojang", perfil.get());
            } else {
                model.addAttribute("errorMojang", "No se encontró el jugador '" + usernameMojang + "' en Mojang.");
            }
            model.addAttribute("busquedaMojang", usernameMojang);
        }
        return "paginas/index";
    }
}