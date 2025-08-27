package com.saludvital.mssaludvital.dto;

public class PacienteUpdateRequest {
        private String nombre;
        private String numeroIdentificacion;
        private java.time.LocalDate fechaNacimiento;

        // Getters y setters
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getNumeroIdentificacion() { return numeroIdentificacion; }
        public void setNumeroIdentificacion(String numeroIdentificacion) { this.numeroIdentificacion = numeroIdentificacion; }
        public java.time.LocalDate getFechaNacimiento() { return fechaNacimiento; }
        public void setFechaNacimiento(java.time.LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    }
