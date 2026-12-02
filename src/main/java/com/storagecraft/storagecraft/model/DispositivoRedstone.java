package com.storagecraft.storagecraft.model;

public class DispositivoRedstone {
    private Integer id;
    private String nombre;
    private String tipo;
    private String seccion;
    private String estado; // "ACTIVO" o "INACTIVO"

    public DispositivoRedstone() {}

    public DispositivoRedstone(Integer id, String nombre, String tipo, String seccion, String estado) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.seccion = seccion;
        this.estado = estado;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}