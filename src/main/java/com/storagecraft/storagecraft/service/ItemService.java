package com.storagecraft.storagecraft.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.storagecraft.storagecraft.model.ItemInventario;
import com.storagecraft.storagecraft.repository.ItemRepository;

@Service
public class ItemService {

    public static final int CAPACIDAD_MAXIMA_COFRE = 3456;

    private final ItemRepository itemRepository;
    private final TransaccionService transaccionService;

    public ItemService(ItemRepository itemRepository, TransaccionService transaccionService) {
        this.itemRepository = itemRepository;
        this.transaccionService = transaccionService;
    }

    public List<ItemInventario> listar() {
        return itemRepository.findAll();
    }

    public Optional<ItemInventario> consultar(Integer id) {
        return itemRepository.findById(id);
    }

    public List<ItemInventario> buscar(String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return listar();
        }
        String filtro = criterio.trim().toLowerCase();
        return itemRepository.findAll().stream()
                .filter(i -> i.getNombre().toLowerCase().contains(filtro)
                        || i.getCategoria().toLowerCase().contains(filtro)
                        || i.getUbicacionCompleta().toLowerCase().contains(filtro))
                .toList();
    }

    public String adicionar(ItemInventario nuevo, String usuario) {
        if (nuevo.getCantidad() <= 0) {
            return "La cantidad debe ser mayor a 0.";
        }
        return itemRepository.adicionar(nuevo, usuario);
    }

    public boolean eliminar(Integer id, String usuario) {
        Optional<ItemInventario> itemOpt = itemRepository.findById(id);
        if (itemOpt.isPresent()) {
            ItemInventario item = itemOpt.get();
            boolean eliminado = itemRepository.deleteById(id);
            if (eliminado) {
                transaccionService.registrar(usuario, item.getNombre(), "ELIMINACION", item.getCantidad());
            }
            return eliminado;
        }
        return false;
    }
}