package com.example.as_agendalocal.models;

public class Usuario
{
    private int id;
    private String correo;
    private String contrasena;
    private int id_rol;

    public Usuario() {
    }

    public Usuario(int id, String correo, String contrasena, int id_rol) {
        this.id = id;
        this.correo = correo;
        this.contrasena = contrasena;
        this.id_rol = id_rol;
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
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public int getId_rol() {
        return id_rol;
    }

    public void setId_rol(int id_rol) {
        this.id_rol = id_rol;
    }
}