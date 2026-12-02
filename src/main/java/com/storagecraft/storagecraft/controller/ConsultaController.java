package com.storagecraft.storagecraft.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.storagecraft.storagecraft.dto.InventarioDetalleDto;
import com.storagecraft.storagecraft.service.ConsultaReporteService;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaReporteService consultaService;

    public ConsultaController(ConsultaReporteService consultaService) {
        this.consultaService = consultaService;
    }

    // Página 1 de consulta en cascada: Almacén -> Sección -> Cofre
    @GetMapping("/ubicacion")
    public String vistaUbicacion(Model model) {
        model.addAttribute("almacenes", consultaService.listarAlmacenes());
        model.addAttribute("resultados", consultaService.consultarPorUbicacion(null, null, null));
        return "paginas/consulta-ubicacion";
    }

    // Página 2 de consulta en cascada: Categoría -> Ítem
    @GetMapping("/catalogo")
    public String vistaCatalogo(Model model) {
        model.addAttribute("categorias", consultaService.listarCategorias());
        model.addAttribute("resultados", consultaService.consultarPorCatalogo(null, null));
        return "paginas/consulta-catalogo";
    }

    // --- Endpoints JSON para alimentar los select en cascada ---

    @GetMapping("/api/secciones")
    @ResponseBody
    public List<String> obtenerSecciones(@RequestParam(required = false) String almacen) {
        return consultaService.listarSeccionesPorAlmacen(almacen);
    }

    @GetMapping("/api/cofres")
    @ResponseBody
    public List<String> obtenerCofres(@RequestParam(required = false) String almacen,
                                      @RequestParam(required = false) String seccion) {
        return consultaService.listarCofresPorSeccion(almacen, seccion);
    }

    @GetMapping("/api/por-ubicacion")
    @ResponseBody
    public List<InventarioDetalleDto> filtrarUbicacion(@RequestParam(required = false) String almacen,
                                                       @RequestParam(required = false) String seccion,
                                                       @RequestParam(required = false) String cofre) {
        return consultaService.consultarPorUbicacion(almacen, seccion, cofre);
    }

    @GetMapping("/api/items-categoria")
    @ResponseBody
    public List<String> obtenerItemsPorCategoria(@RequestParam(required = false) String categoria) {
        return consultaService.listarItemsPorCategoria(categoria);
    }

    @GetMapping("/api/por-catalogo")
    @ResponseBody
    public List<InventarioDetalleDto> filtrarCatalogo(@RequestParam(required = false) String categoria,
                                                      @RequestParam(required = false) String item) {
        return consultaService.consultarPorCatalogo(categoria, item);
    }
}