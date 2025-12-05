package org.example.models.dto;

import java.sql.Timestamp;

public class ReseniaDTO {
    private int reseniaId;
    private int calificacion;
    private String comentario;
    private String nombreCliente; // Para mostrar "Juan Pérez dice: ..."
    private Timestamp fechaCreacion;

    public ReseniaDTO(int reseniaId, int calificacion, String comentario, String nombreCliente, Timestamp fechaCreacion) {
        this.reseniaId = reseniaId;
        this.calificacion = calificacion;
        this.comentario = comentario;
        this.nombreCliente = nombreCliente;
        this.fechaCreacion = fechaCreacion;
    }

    public int getReseniaId() { return reseniaId; }
    public int getCalificacion() { return calificacion; }
    public String getComentario() { return comentario; }
    public String getNombreCliente() { return nombreCliente; }
    public Timestamp getFechaCreacion() { return fechaCreacion; }
}