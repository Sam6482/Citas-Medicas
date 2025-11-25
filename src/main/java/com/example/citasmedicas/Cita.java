package com.example.citasmedicas;

import java.time.LocalDate;

public class Cita {
    private int id;
    private String servicio;
    private LocalDate fecha;
    private String hora;
    private String estado;
    private String paciente; // NUEVO CAMPO

    public Cita(int id, String servicio, LocalDate fecha, String hora, String estado, String paciente) {
        this.id = id;
        this.servicio = servicio;
        this.fecha = fecha;
        this.hora = hora;
        this.estado = estado;
        this.paciente = paciente;
    }

    public int getId() { return id; }
    public String getServicio() { return servicio; }
    public LocalDate getFecha() { return fecha; }
    public String getHora() { return hora; }
    public String getEstado() { return estado; }
    public String getPaciente() { return paciente; } // Nuevo Getter

    public void setServicio(String servicio) { this.servicio = servicio; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public void setHora(String hora) { this.hora = hora; }
    public void setPaciente(String paciente) { this.paciente = paciente; }
}