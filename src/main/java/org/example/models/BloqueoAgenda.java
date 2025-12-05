package org.example.models;
import java.sql.Timestamp;

public class BloqueoAgenda {
    int bloqueoId;
    int musicoId;
    Timestamp fechaInicio;
    Timestamp fechaFin;
    String motivo;

    public int getBloqueoId() {
        return bloqueoId;
    }
    public void setBloqueoId(int bloqueoId) {
        this.bloqueoId = bloqueoId;
    }
    public int getMusicoId() {
        return musicoId;
    }
    public void setMusicoId(int musicoId) {
        this.musicoId = musicoId;
    }
    public Timestamp getFechaInicio() {
        return fechaInicio;
    }
    public void setFechaInicio(Timestamp fechaInicio) {
        this.fechaInicio = fechaInicio;
    }
    public Timestamp getFechaFin() {
        return fechaFin;
    }
    public void setFechaFin(Timestamp fechaFin) {
        this.fechaFin = fechaFin;
    }
    public String getMotivo() {
        return motivo;
    }
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
