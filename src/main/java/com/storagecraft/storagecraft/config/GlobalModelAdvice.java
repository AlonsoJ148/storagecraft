package com.storagecraft.storagecraft.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "com.storagecraft.storagecraft.controller")
public class GlobalModelAdvice {

    @ModelAttribute
    public void agregarDatosSesion(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            boolean esOperador = auth.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_OPERADOR".equals(a.getAuthority()));

            model.addAttribute("usuarioActual", auth.getName());
            model.addAttribute("esOperador", esOperador);
            model.addAttribute("rolEtiqueta", esOperador ? "OPERADOR" : "JUGADOR");
        } else {
            model.addAttribute("usuarioActual", null);
            model.addAttribute("esOperador", false);
            model.addAttribute("rolEtiqueta", "");
        }
    }
}