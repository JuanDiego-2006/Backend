package org.example.models;

public class ZonaServicio {
    private int zonaServicioId;
    private int musicoId;
    private int ciudadId;
    private double costoTraslado;

    public int getZonaServicioId() { return zonaServicioId; }
    public void setZonaServicioId(int zonaServicioId) { this.zonaServicioId = zonaServicioId; }

    public int getMusicoId() { return musicoId; }
    public void setMusicoId(int musicoId) { this.musicoId = musicoId; }

    public int getCiudadId() { return ciudadId; }
    public void setCiudadId(int ciudadId) { this.ciudadId = ciudadId; }

    public double getCostoTraslado() { return costoTraslado; }
    public void setCostoTraslado(double costoTraslado) { this.costoTraslado = costoTraslado; }
}