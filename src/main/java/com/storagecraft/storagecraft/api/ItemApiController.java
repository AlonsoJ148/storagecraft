package com.storagecraft.storagecraft.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.storagecraft.storagecraft.model.ItemInventario;
import com.storagecraft.storagecraft.service.ItemService;

@RestController
@RequestMapping("/api/items")
public class ItemApiController {

    private final ItemService itemService;

    public ItemApiController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemInventario> listar(@RequestParam(required = false) String criterio) {
        return itemService.buscar(criterio);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemInventario> obtenerPorId(@PathVariable Integer id) {
        return itemService.consultar(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody ItemInventario item) {
        if (item.getNombre() == null || item.getNombre().isBlank()
                || item.getCategoria() == null || item.getCategoria().isBlank()
                || item.getAlmacen() == null || item.getAlmacen().isBlank()
                || item.getSeccion() == null || item.getSeccion().isBlank()
                || item.getCofre() == null || item.getCofre().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Todos los campos de texto son obligatorios."));
        }

        String error = itemService.adicionar(item, "API-EXTERNA");
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("error", error));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Ítem registrado correctamente desde la API."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Integer id) {
        if (itemService.eliminar(id, "API-EXTERNA")) {
            return ResponseEntity.ok(Map.of("mensaje", "Ítem eliminado."));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Ítem no encontrado."));
    }
}