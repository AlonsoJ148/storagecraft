package com.storagecraft.storagecraft.controller;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.storagecraft.storagecraft.dto.ResumenGraficoDto;
import com.storagecraft.storagecraft.service.ConsultaReporteService;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ConsultaReporteService reporteService;

    public ReporteController(ConsultaReporteService reporteService) {
        this.reporteService = reporteService;
    }

    // Página 1 de gráficos: Barras (Stock por categoría) + Circular (Ocupación de cofres)
    @GetMapping("/inventario")
    public String graficosInventario(Model model) {
        ResumenGraficoDto porCategoria = reporteService.stockPorCategoria();
        ResumenGraficoDto ocupacion = reporteService.ocupacionGlobalCofres();

        model.addAttribute("catLabels", porCategoria.etiquetas());
        model.addAttribute("catValores", porCategoria.valores());
        model.addAttribute("ocuLabels", ocupacion.etiquetas());
        model.addAttribute("ocuValores", ocupacion.valores());
        return "paginas/graficos-inventario";
    }

    // Página 2 de gráficos: Lineal (Flujo semanal) + Circular/Barras (Estado Redstone)
    @GetMapping("/movimientos")
    public String graficosMovimientos(Model model) {
        ResumenGraficoDto redstone = reporteService.estadoDispositivosRedstone();
        Map<String, Integer> ops = reporteService.resumenOperacionesTransacciones();

        // Serie semanal con el día actual alimentado por las transacciones reales en curso
        List<String> dias = List.of("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Hoy");
        List<Integer> ingresosSemana = List.of(1200, 1850, 3100, 2400, 4050, 5200, ops.get("ingresos"));
        List<Integer> salidasSemana = List.of(750, 1100, 1400, 1950, 1650, 3400, ops.get("salidas"));

        model.addAttribute("diasLabels", dias);
        model.addAttribute("ingresosSerie", ingresosSemana);
        model.addAttribute("salidasSerie", salidasSemana);
        model.addAttribute("redstoneLabels", redstone.etiquetas());
        model.addAttribute("redstoneValores", redstone.valores());
        return "paginas/graficos-movimientos";
    }
}