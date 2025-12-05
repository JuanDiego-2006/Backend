package org.example.models;

public class Paquete {

    private int paqueteId;
    private int musicoId;
    private String nombrePaquete;
    private String descripcion;
    private double duracionHoras;
    private double precioBase;
    private String elementosIncluidos;
    private boolean activo;

    public int getPaqueteId() {
        return paqueteId;
    }

    public void setPaqueteId(int paqueteId) {
        this.paqueteId = paqueteId;
    }

    public int getMusicoId() {
        return musicoId;
    }

    public void setMusicoId(int musicoId) {
        this.musicoId = musicoId;
    }

    public String getNombrePaquete() {
        return nombrePaquete;
    }

    public void setNombrePaquete(String nombrePaquete) {
        this.nombrePaquete = nombrePaquete;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(double duracionHoras) {
        this.duracionHoras = duracionHoras;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public String getElementosIncluidos() {
        return elementosIncluidos;
    }

    public void setElementosIncluidos(String elementosIncluidos) {
        this.elementosIncluidos = elementosIncluidos;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}