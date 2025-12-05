package org.example.models;

import java.sql.Timestamp;

public class Contratacion {
    private int contratacionId;
    private int cotizacionId;
    private int solicitudId;

    private Timestamp fechaEventoInicio;
    private Timestamp fechaEventoFin;
    private String direccionEvento;
    private double montoTotal;
    private double montoAdelantoRequerido;
    private String referenciaPago;
    private int estadoId;
    private Timestamp fechaAcuerdo;
    private Timestamp fechaLimitePago;
    private Timestamp fechaPagoAdelanto;

    public int getSolicitudId() { return solicitudId; }
    public void setSolicitudId(int solicitudId) { this.solicitudId = solicitudId; }

    public int getContratacionId() { return contratacionId; }
    public void setContratacionId(int contratacionId) { this.contratacionId = contratacionId; }
    public int getCotizacionId() { return cotizacionId; }
    public void setCotizacionId(int cotizacionId) { this.cotizacionId = cotizacionId; }
    public Timestamp getFechaEventoInicio() { return fechaEventoInicio; }
    public void setFechaEventoInicio(Timestamp fechaEventoInicio) { this.fechaEventoInicio = fechaEventoInicio; }
    public Timestamp getFechaEventoFin() { return fechaEventoFin; }
    public void setFechaEventoFin(Timestamp fechaEventoFin) { this.fechaEventoFin = fechaEventoFin; }
    public String getDireccionEvento() { return direccionEvento; }
    public void setDireccionEvento(String direccionEvento) { this.direccionEvento = direccionEvento; }
    public double getMontoTotal() { return montoTotal; }
    public void setMontoTotal(double montoTotal) { this.montoTotal = montoTotal; }
    public double getMontoAdelantoRequerido() { return montoAdelantoRequerido; }
    public void setMontoAdelantoRequerido(double montoAdelantoRequerido) { this.montoAdelantoRequerido = montoAdelantoRequerido; }
    public String getReferenciaPago() { return referenciaPago; }
    public void setReferenciaPago(String referenciaPago) { this.referenciaPago = referenciaPago; }
    public int getEstadoId() { return estadoId; }
    public void setEstadoId(int estadoId) { this.estadoId = estadoId; }
    public Timestamp getFechaAcuerdo() { return fechaAcuerdo; }
    public void setFechaAcuerdo(Timestamp fechaAcuerdo) { this.fechaAcuerdo = fechaAcuerdo; }
    public Timestamp getFechaLimitePago() { return fechaLimitePago; }
    public void setFechaLimitePago(Timestamp fechaLimitePago) { this.fechaLimitePago = fechaLimitePago; }
    public Timestamp getFechaPagoAdelanto() { return fechaPagoAdelanto; }
    public void setFechaPagoAdelanto(Timestamp fechaPagoAdelanto) { this.fechaPagoAdelanto = fechaPagoAdelanto; }
}