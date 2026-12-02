package com.storagecraft.storagecraft.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TransaccionInventario {
    private Integer id;
    private String jugador;
    private String itemNombre;
    private String tipoOperacion; // "INGRESO", "RETIRO", "ELIMINACION"
    private int cantidad;
    private LocalDateTime fechaHora;

    public TransaccionInventario() {}

    public TransaccionInventario(Integer id, String jugador, String itemNombre, String tipoOperacion, int cantidad, LocalDateTime fechaHora) {
        this.id = id;
        this.jugador = jugador;
        this.itemNombre = itemNombre;
        this.tipoOperacion = tipoOperacion;
        this.cantidad = cantidad;
        this.fechaHora = fechaHora;
    }

    public String getFechaFormateada() {
        return fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getJugador() { return jugador; }
    public void setJugador(String jugador) { this.jugador = jugador; }

    public String getItemNombre() { return itemNombre; }
    public void setItemNombre(String itemNombre) { this.itemNombre = itemNombre; }

    public String getTipoOperacion() { return tipoOperacion; }
    public void setTipoOperacion(String tipoOperacion) { this.tipoOperacion = tipoOperacion; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
}