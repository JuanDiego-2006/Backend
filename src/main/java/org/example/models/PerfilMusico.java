package org.example.models;

import java.sql.Timestamp;

public class PerfilMusico {
    private int musicoId;
    private String nombreArtistico;
    private String descripcion;
    private int ubicacionPrincipalId;
    private String fotoPerfilUrl;
    private double calificacionPromedio;
    private int totalResenas;
    private boolean perfilVisible;
    private Timestamp fechaCreacion;

    public int getMusicoId() {return musicoId;}

    public void setMusicoId(int musicoId) {this.musicoId = musicoId;}

    public String getNombreArtistico() {return nombreArtistico;}

    public void setNombreArtistico(String nombreArtistico) {this.nombreArtistico = nombreArtistico;}

    public String getDescripcion() {return descripcion;}

    public void setDescripcion(String descripcion) {this.descripcion = descripcion;}

    public int getUbicacionPrincipalId() {return ubicacionPrincipalId;}

    public void setUbicacionPrincipalId(int ubicacionPrincipalId) {this.ubicacionPrincipalId = ubicacionPrincipalId;}

    public String getFotoPerfilUrl() {return fotoPerfilUrl;}

    public void setFotoPerfilUrl(String fotoPerfilUrl) {this.fotoPerfilUrl = fotoPerfilUrl;}

    public double getCalificacionPromedio() {return calificacionPromedio;}

    public void setCalificacionPromedio(double calificacionPromedio) {this.calificacionPromedio = calificacionPromedio;}

    public int getTotalResenas() {return totalResenas;}

    public void setTotalResenas(int totalResenas) {this.totalResenas = totalResenas;}

    public boolean isPerfilVisible() {return perfilVisible;}

    public void setPerfilVisible(boolean perfilVisible) {this.perfilVisible = perfilVisible;}

    public Timestamp getFechaCreacion() {return fechaCreacion;}

    public void setFechaCreacion(Timestamp fechaCreacion) {this.fechaCreacion = fechaCreacion;}
}