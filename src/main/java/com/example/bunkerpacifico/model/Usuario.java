package com.example.bunkerpacifico.model;

public class Usuario {
    private int id;
    private String correo;
    private String contrasena;
    private String nombreCompleto;
    private String rol;
    private boolean activo;

    public Usuario() {
    }

    public Usuario(int id, String correo, String contrasena, String nombreCompleto, String rol, boolean activo) {
        this.id = id;
        setCorreo(correo);
        setContrasena(contrasena);
        setNombreCompleto(nombreCompleto);
        setRol(rol);
        this.activo = activo;
    }

    public Usuario(String correo, String contrasena, String nombreCompleto, String rol, boolean activo) {
        this(0, correo, contrasena, nombreCompleto, rol, activo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo del usuario no puede estar vacío.");
        }
        this.correo = correo.trim().toLowerCase();
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        if (contrasena == null || contrasena.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }
        this.contrasena = contrasena;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = (rol == null || rol.trim().isEmpty()) ? "OPERADOR" : rol.trim().toUpperCase();
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}