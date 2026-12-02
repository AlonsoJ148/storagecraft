package com.storagecraft.storagecraft.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.storagecraft.storagecraft.dto.InventarioDetalleDto;
import com.storagecraft.storagecraft.dto.ResumenGraficoDto;
import com.storagecraft.storagecraft.model.DispositivoRedstone;
import com.storagecraft.storagecraft.model.ItemInventario;
import com.storagecraft.storagecraft.model.TransaccionInventario;

@Service
public class ConsultaReporteService {

    private final ItemService itemService;
    private final DispositivoService dispositivoService;
    private final TransaccionService transaccionService;

    public ConsultaReporteService(ItemService itemService,
                                  DispositivoService dispositivoService,
                                  TransaccionService transaccionService) {
        this.itemService = itemService;
        this.dispositivoService = dispositivoService;
        this.transaccionService = transaccionService;
    }

    // --- CASCADA 1: Almacén -> Sección -> Cofre ---

    public List<String> listarAlmacenes() {
        return itemService.listar().stream()
                .map(ItemInventario::getAlmacen)
                .distinct()
                .sorted()
                .toList();
    }

    public List<String> listarSeccionesPorAlmacen(String almacen) {
        return itemService.listar().stream()
                .filter(i -> almacen == null || almacen.isBlank() || i.getAlmacen().equalsIgnoreCase(almacen))
                .map(ItemInventario::getSeccion)
                .distinct()
                .sorted()
                .toList();
    }

    public List<String> listarCofresPorSeccion(String almacen, String seccion) {
        return itemService.listar().stream()
                .filter(i -> almacen == null || almacen.isBlank() || i.getAlmacen().equalsIgnoreCase(almacen))
                .filter(i -> seccion == null || seccion.isBlank() || i.getSeccion().equalsIgnoreCase(seccion))
                .map(ItemInventario::getCofre)
                .distinct()
                .sorted()
                .toList();
    }

    public List<InventarioDetalleDto> consultarPorUbicacion(String almacen, String seccion, String cofre) {
        return itemService.listar().stream()
                .filter(i -> almacen == null || almacen.isBlank() || i.getAlmacen().equalsIgnoreCase(almacen))
                .filter(i -> seccion == null || seccion.isBlank() || i.getSeccion().equalsIgnoreCase(seccion))
                .filter(i -> cofre == null || cofre.isBlank() || i.getCofre().equalsIgnoreCase(cofre))
                .map(this::convertirADto)
                .toList();
    }

    // --- CASCADA 2: Categoría -> Ítem ---

    public List<String> listarCategorias() {
        return itemService.listar().stream()
                .map(ItemInventario::getCategoria)
                .distinct()
                .sorted()
                .toList();
    }

    public List<String> listarItemsPorCategoria(String categoria) {
        return itemService.listar().stream()
                .filter(i -> categoria == null || categoria.isBlank() || i.getCategoria().equalsIgnoreCase(categoria))
                .map(ItemInventario::getNombre)
                .distinct()
                .sorted()
                .toList();
    }

    public List<InventarioDetalleDto> consultarPorCatalogo(String categoria, String itemNombre) {
        return itemService.listar().stream()
                .filter(i -> categoria == null || categoria.isBlank() || i.getCategoria().equalsIgnoreCase(categoria))
                .filter(i -> itemNombre == null || itemNombre.isBlank() || i.getNombre().equalsIgnoreCase(itemNombre))
                .map(this::convertirADto)
                .toList();
    }

    // --- DATOS PARA GRÁFICOS CHART.JS ---

    public ResumenGraficoDto stockPorCategoria() {
        Map<String, Integer> totales = new LinkedHashMap<>();
        for (ItemInventario item : itemService.listar()) {
            totales.merge(item.getCategoria(), item.getCantidad(), Integer::sum);
        }
        return new ResumenGraficoDto(List.copyOf(totales.keySet()), List.copyOf(totales.values()));
    }

    public ResumenGraficoDto ocupacionGlobalCofres() {
        List<ItemInventario> items = itemService.listar();
        int totalOcupado = items.stream().mapToInt(ItemInventario::getCantidad).sum();
        long cofresActivos = items.stream()
                .map(ItemInventario::getUbicacionCompleta)
                .distinct()
                .count();
        int capacidadTotal = (int) Math.max(1, cofresActivos) * ItemService.CAPACIDAD_MAXIMA_COFRE;
        int disponible = Math.max(0, capacidadTotal - totalOcupado);

        return new ResumenGraficoDto(
                List.of("Espacio Ocupado (ítems)", "Espacio Disponible (ítems)"),
                List.of(totalOcupado, disponible)
        );
    }

    public ResumenGraficoDto estadoDispositivosRedstone() {
        List<DispositivoRedstone> dispositivos = dispositivoService.listar();
        int activos = (int) dispositivos.stream().filter(d -> "ACTIVO".equalsIgnoreCase(d.getEstado())).count();
        int inactivos = dispositivos.size() - activos;
        return new ResumenGraficoDto(List.of("Activos", "Inactivos"), List.of(activos, inactivos));
    }

    public Map<String, Integer> resumenOperacionesTransacciones() {
        List<TransaccionInventario> lista = transaccionService.listar();
        int ingresos = lista.stream()
                .filter(t -> "INGRESO".equalsIgnoreCase(t.getTipoOperacion()))
                .mapToInt(TransaccionInventario::getCantidad)
                .sum();
        int salidas = lista.stream()
                .filter(t -> !"INGRESO".equalsIgnoreCase(t.getTipoOperacion()))
                .mapToInt(TransaccionInventario::getCantidad)
                .sum();
        Map<String, Integer> resultado = new LinkedHashMap<>();
        resultado.put("ingresos", ingresos);
        resultado.put("salidas", salidas);
        return resultado;
    }

    private InventarioDetalleDto convertirADto(ItemInventario i) {
        double porcentaje = Math.round(((double) i.getCantidad() / ItemService.CAPACIDAD_MAXIMA_COFRE) * 1000.0) / 10.0;
        String estado;
        if (porcentaje >= 95.0) {
            estado = "CRÍTICO";
        } else if (porcentaje >= 70.0) {
            estado = "ALTO";
        } else {
            estado = "ÓPTIMO";
        }
        return new InventarioDetalleDto(
                i.getId(),
                i.getNombre(),
                i.getCategoria(),
                i.getAlmacen(),
                i.getSeccion(),
                i.getCofre(),
                i.getCantidad(),
                porcentaje,
                estado
        );
    }
}