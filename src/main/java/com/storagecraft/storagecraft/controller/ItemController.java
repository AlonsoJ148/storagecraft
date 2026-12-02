package com.storagecraft.storagecraft.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.storagecraft.storagecraft.model.ItemInventario;
import com.storagecraft.storagecraft.service.ItemService;

@Controller
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String criterio, Model model) {
        model.addAttribute("items", itemService.buscar(criterio));
        model.addAttribute("criterio", criterio);
        model.addAttribute("nuevoItem", new ItemInventario());
        return "paginas/inventario";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute ItemInventario nuevoItem, Authentication auth, RedirectAttributes flash) {
        String usuario = auth != null ? auth.getName() : "sistema";
        String error = itemService.adicionar(nuevoItem, usuario);
        if (error != null) {
            flash.addFlashAttribute("error", error);
        } else {
            flash.addFlashAttribute("exito", "Ítem registrado correctamente en el almacén.");
        }
        return "redirect:/items";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, Authentication auth, RedirectAttributes flash) {
        String usuario = auth != null ? auth.getName() : "sistema";
        if (itemService.eliminar(id, usuario)) {
            flash.addFlashAttribute("exito", "Registro eliminado del inventario.");
        }
        return "redirect:/items";
    }
}