package org.example.models;

import java.sql.Timestamp;

public class Cotizacion {
    private int cotizacionId;
    private int solicitudId;
    private int musicoId;
    private int clienteId;
    private Integer paqueteId;
    private double precioPaqueteSnapshot;
    private double costoTraslado;
    private double costoManualAdicional;
    private double montoTotal;
    private String detallesCotizacion;
    private int estadoId;
    private Timestamp fechaCreacion;

    public int getCotizacionId() {
        return cotizacionId;
    }

    public void setCotizacionId(int cotizacionId) {
        this.cotizacionId = cotizacionId;
    }

    public int getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(int solicitudId) {
        this.solicitudId = solicitudId;
    }

    public int getMusicoId() {
        return musicoId;
    }

    public void setMusicoId(int musicoId) {
        this.musicoId = musicoId;
    }

    public int getClienteId() {
        return clienteId;
    }

    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
    }

    public Integer getPaqueteId() {
        return paqueteId;
    }

    public void setPaqueteId(Integer paqueteId) {
        this.paqueteId = paqueteId;
    }

    public double getPrecioPaqueteSnapshot() {
        return precioPaqueteSnapshot;
    }

    public void setPrecioPaqueteSnapshot(double precioPaqueteSnapshot) {
        this.precioPaqueteSnapshot = precioPaqueteSnapshot;
    }

    public double getCostoTraslado() {
        return costoTraslado;
    }

    public void setCostoTraslado(double costoTraslado) {
        this.costoTraslado = costoTraslado;
    }

    public double getCostoManualAdicional() {
        return costoManualAdicional;
    }

    public void setCostoManualAdicional(double costoManualAdicional) {
        this.costoManualAdicional = costoManualAdicional;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        this.montoTotal = montoTotal;
    }

    public String getDetallesCotizacion() {
        return detallesCotizacion;
    }

    public void setDetallesCotizacion(String detallesCotizacion) {
        this.detallesCotizacion = detallesCotizacion;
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