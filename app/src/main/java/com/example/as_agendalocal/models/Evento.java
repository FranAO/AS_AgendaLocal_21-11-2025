package com.example.as_agendalocal.models;

public class Evento {
    private int id;
    private int id_remoto;
    private String nombre;
    private String descripcion;
    private String fecha_hora;
    private String fecha_fin;
    private double latitud;
    private double longitud;
    private String direccion_texto;
    private int id_organizador;
    private int id_categoria;
    private int num_participantes;
    private int estado;

    public Evento() {}
    public int getId_remoto() { return id_remoto; }
    public void setId_remoto(int id_remoto) { this.id_remoto = id_remoto; }

    public int getEstado() { return estado; }
    public void setEstado(int estado) { this.estado = estado; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getFecha_hora() { return fecha_hora; }
    public void setFecha_hora(String fecha_hora) { this.fecha_hora = fecha_hora; }
    public String getFecha_fin() { return fecha_fin; }
    public void setFecha_fin(String fecha_fin) { this.fecha_fin = fecha_fin; }
    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }
    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }
    public String getDireccion_texto() { return direccion_texto; }
    public void setDireccion_texto(String direccion_texto) { this.direccion_texto = direccion_texto; }
    public int getId_organizador() { return id_organizador; }
    public void setId_organizador(int id_organizador) { this.id_organizador = id_organizador; }
    public int getId_categoria() { return id_categoria; }
    public void setId_categoria(int id_categoria) { this.id_categoria = id_categoria; }
    public int getNum_participantes() { return num_participantes; }
    public void setNum_participantes(int num_participantes) { this.num_participantes = num_participantes; }
}