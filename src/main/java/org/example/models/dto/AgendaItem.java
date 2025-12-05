package org.example.models.dto;

import java.sql.Timestamp;

public class AgendaItem {
    private String tipo;
    private int referenciaId;
    private int contratacionId; // <--- NUEVO CAMPO
    private Timestamp fechaInicio;
    private Timestamp fechaFin;
    private String titulo;
    private int estadoId;

    // Constructor actualizado
    public AgendaItem(String tipo, int referenciaId, int contratacionId, Timestamp fechaInicio, Timestamp fechaFin, String titulo, int estadoId) {
        this.tipo = tipo;
        this.referenciaId = referenciaId;
        this.contratacionId = contratacionId; // <--- ASIGNAR
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.titulo = titulo;
        this.estadoId = estadoId;
    }

    public String getTipo() { return tipo; }
    public int getReferenciaId() { return referenciaId; }
    public int getContratacionId() { return contratacionId; }
    public Timestamp getFechaInicio() { return fechaInicio; }
    public Timestamp getFechaFin() { return fechaFin; }
    public String getTitulo() { return titulo; }
    public int getEstadoId() { return estadoId; }
}