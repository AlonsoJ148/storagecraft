package com.storagecraft.storagecraft.model;

public class ItemInventario {
    private Integer id;
    private String nombre;
    private String categoria;
    private String almacen;
    private String seccion;
    private String cofre;
    private int cantidad;

    public ItemInventario() {}

    public ItemInventario(Integer id, String nombre, String categoria, String almacen, String seccion, String cofre, int cantidad) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.almacen = almacen;
        this.seccion = seccion;
        this.cofre = cofre;
        this.cantidad = cantidad;
    }

    public String getUbicacionCompleta() {
        return almacen + " / " + seccion + " - " + cofre;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getAlmacen() { return almacen; }
    public void setAlmacen(String almacen) { this.almacen = almacen; }

    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }

    public String getCofre() { return cofre; }
    public void setCofre(String cofre) { this.cofre = cofre; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}