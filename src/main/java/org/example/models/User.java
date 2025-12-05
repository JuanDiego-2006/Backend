package org.example.models;

import java.sql.Timestamp;

public class User {
    private int usuarioId;
    private String nombreCompleto;
    private String email;
    private String telefono;
    private String passwordHash;
    private int tipoUsuarioId;
    private Timestamp fechaRegistro;
    private boolean activo;

    public int getUsuarioId() {return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public int getTipoUsuarioId() { return tipoUsuarioId; }
    public void setTipoUsuarioId(int tipoUsuarioId) { this.tipoUsuarioId = tipoUsuarioId; }
    public Timestamp getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Timestamp fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}