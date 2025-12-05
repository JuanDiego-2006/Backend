package org.example.models;

import java.sql.Timestamp;

public class SolicitudCotizacion {
    private int solicitudId;
    private int clienteId;
    private int musicoId;
    private Timestamp fechaEventoDeseada;
    private double duracionEstimadaHoras;
    private int ciudadEventoId;
    private String detallesPeticion;
    private int estadoId;
    private Timestamp fechaCreacion;

    public int getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(int solicitudId) {
        this.solicitudId = solicitudId;
    }

    public int getClienteId() {
        return clienteId;
    }

    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
    }

    public int getMusicoId() {
        return musicoId;
    }

    public void setMusicoId(int musicoId) {
        this.musicoId = musicoId;
    }

    public Timestamp getFechaEventoDeseada() {
        return fechaEventoDeseada;
    }

    public void setFechaEventoDeseada(Timestamp fechaEventoDeseada) {
        this.fechaEventoDeseada = fechaEventoDeseada;
    }

    public double getDuracionEstimadaHoras() {
        return duracionEstimadaHoras;
    }

    public void setDuracionEstimadaHoras(double duracionEstimadaHoras) {
        this.duracionEstimadaHoras = duracionEstimadaHoras;
    }

    public int getCiudadEventoId() {
        return ciudadEventoId;
    }

    public void setCiudadEventoId(int ciudadEventoId) {
        this.ciudadEventoId = ciudadEventoId;
    }

    public String getDetallesPeticion() {
        return detallesPeticion;
    }

    public void setDetallesPeticion(String detallesPeticion) {
        this.detallesPeticion = detallesPeticion;
    }

    public int getEstadoId() {
        return estadoId;
    }

    public void setEstadoId(int estadoId) {
        this.estadoId = estadoId;
    }

    public Timestamp getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Timestamp fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}