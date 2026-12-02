package com.storagecraft.storagecraft.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.storagecraft.storagecraft.service.TransaccionService;

@Controller
public class TransaccionController {

    private final TransaccionService transaccionService;

    public TransaccionController(TransaccionService transaccionService) {
        this.transaccionService = transaccionService;
    }

    @GetMapping("/transacciones")
    public String listar(Model model) {
        model.addAttribute("transacciones", transaccionService.listar());
        return "paginas/transacciones";
    }
}