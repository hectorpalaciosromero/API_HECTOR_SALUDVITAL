package com.saludvital.mssaludvital.service;

import com.saludvital.mssaludvital.entity.Paciente;
import com.saludvital.mssaludvital.entity.User;
import com.saludvital.mssaludvital.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PacienteService {
    
    @Autowired
    private PacienteRepository pacienteRepository;

    public List<Paciente> findAll() {
        return pacienteRepository.findAll();
    }

    public Optional<Paciente> findById(Long id) {
        return pacienteRepository.findById(id);
    }

    public Optional<Paciente> findByNumeroIdentificacion(String numeroIdentificacion) {
        return pacienteRepository.findByNumeroIdentificacion(numeroIdentificacion);
    }

    public Optional<Paciente> findByUsuarioEmail(String email) {
        return pacienteRepository.findByUsuarioEmail(email);
    }

    public Optional<Paciente> findByUsuarioId(Long userId) {
        return pacienteRepository.findByUsuarioId(userId);
    }

    public boolean existsByNumeroIdentificacion(String numeroIdentificacion) {
        return pacienteRepository.existsByNumeroIdentificacion(numeroIdentificacion);
    }

    public Paciente save(Paciente paciente) {
        return pacienteRepository.save(paciente);
    }

    public void deleteById(Long id) {
        pacienteRepository.deleteById(id);
    }

    public Paciente createPaciente(String nombre, String numeroIdentificacion, 
                                  java.time.LocalDate fechaNacimiento, User usuario) {
        if (existsByNumeroIdentificacion(numeroIdentificacion)) {
            throw new RuntimeException("Ya existe un paciente con el número de identificación: " + numeroIdentificacion);
        }
        
        Paciente paciente = new Paciente(nombre, numeroIdentificacion, fechaNacimiento);
        paciente.setUsuario(usuario);
        return save(paciente);
    }

    public Paciente updatePaciente(Long id, String nombre, String numeroIdentificacion, 
                                  java.time.LocalDate fechaNacimiento) {
        Paciente paciente = findById(id)
                .orElseThrow(() -> new RuntimeException("Paciente no encontrado con id: " + id));
        
        if (!paciente.getNumeroIdentificacion().equals(numeroIdentificacion) && 
            existsByNumeroIdentificacion(numeroIdentificacion)) {
            throw new RuntimeException("Ya existe un paciente con el número de identificación: " + numeroIdentificacion);
        }
        
        paciente.setNombre(nombre);
        paciente.setNumeroIdentificacion(numeroIdentificacion);
        paciente.setFechaNacimiento(fechaNacimiento);
        
        return save(paciente);
    }
}