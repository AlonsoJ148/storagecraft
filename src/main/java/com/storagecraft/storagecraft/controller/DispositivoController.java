package com.storagecraft.storagecraft.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.storagecraft.storagecraft.model.DispositivoRedstone;
import com.storagecraft.storagecraft.service.DispositivoService;

@Controller
@RequestMapping("/dispositivos")
public class DispositivoController {

    private final DispositivoService dispositivoService;

    public DispositivoController(DispositivoService dispositivoService) {
        this.dispositivoService = dispositivoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("dispositivos", dispositivoService.listar());
        model.addAttribute("nuevoDispositivo", new DispositivoRedstone());
        return "paginas/dispositivos";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute DispositivoRedstone nuevoDispositivo, RedirectAttributes flash) {
        dispositivoService.guardar(nuevoDispositivo);
        flash.addFlashAttribute("exito", "Dispositivo Redstone registrado.");
        return "redirect:/dispositivos";
    }

    @PostMapping("/alternar/{id}")
    public String alternar(@PathVariable Integer id) {
        dispositivoService.alternarSenal(id);
        return "redirect:/dispositivos";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes flash) {
        dispositivoService.eliminar(id);
        flash.addFlashAttribute("exito", "Dispositivo eliminado.");
        return "redirect:/dispositivos";
    }
}