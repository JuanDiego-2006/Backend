package org.example.models;

public class Ciudad {
    private int ciudadId;
    private String nombre;
    private String estadoOProvincia;
    private String pais;

    public Ciudad() {}

    public int getCiudadId() { return ciudadId; }
    public void setCiudadId(int ciudadId) { this.ciudadId = ciudadId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEstadoOProvincia() { return estadoOProvincia; }
    public void setEstadoOProvincia(String estadoOProvincia) { this.estadoOProvincia = estadoOProvincia; }
    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }
}