package org.example.models;

public class Recurso {
    private int recursoId;
    private int musicoId;
    private int tipoRecursoId;
    private String url;
    private int orden;

    public int getRecursoId() {
        return recursoId;
    }
    public void setRecursoId(int RecursoId) {
        this.recursoId = RecursoId;
    }
    public int getMusicoId() {
        return musicoId;
    }
    public void setMusicoId(int musicoId) {
        this.musicoId = musicoId;
    }
    public int getTipoRecursoId() {
        return tipoRecursoId;
    }
    public void setTipoRecursoId(int tipoRecursoId) {
        this.tipoRecursoId = tipoRecursoId;
    }
    public String getUrl() {
        return url;
    }
    public void setUrl(String url) {
        this.url = url;
    }
    public int getOrden() {
        return orden;
    }
    public void setOrden(int orden) {
        this.orden = orden;
    }
}
