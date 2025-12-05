package org.example.models;

import java.sql.Timestamp;

public class Resenia {
    private int reseniaId;
    private int contratacionId;
    private int calificacion; // 1 a 5
    private String comentario;
    private Timestamp fechaCreacion;

    public int getReseniaId() { return reseniaId; }
    public void setReseniaId(int reseniaId) { this.reseniaId = reseniaId; }

    public int getContratacionId() { return contratacionId; }
    public void setContratacionId(int contratacionId) { this.contratacionId = contratacionId; }

    public int getCalificacion() { return calificacion; }
    public void setCalificacion(int calificacion) { this.calificacion = calificacion; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public Timestamp getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Timestamp fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}