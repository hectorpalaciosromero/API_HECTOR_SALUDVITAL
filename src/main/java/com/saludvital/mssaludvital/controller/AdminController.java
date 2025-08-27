package com.saludvital.mssaludvital.controller;

import com.saludvital.mssaludvital.dto.ApiResponse;
import com.saludvital.mssaludvital.dto.MedicoRequest;
import com.saludvital.mssaludvital.dto.MedicoUpdateRequest;
import com.saludvital.mssaludvital.dto.PacienteRequest;
import com.saludvital.mssaludvital.dto.PacienteUpdateRequest;
import com.saludvital.mssaludvital.entity.Medico;
import com.saludvital.mssaludvital.entity.Paciente;
import com.saludvital.mssaludvital.entity.Role;
import com.saludvital.mssaludvital.entity.User;
import com.saludvital.mssaludvital.enums.RoleName;
import com.saludvital.mssaludvital.repository.RoleRepository;
import com.saludvital.mssaludvital.service.MedicoService;
import com.saludvital.mssaludvital.service.PacienteService;
import com.saludvital.mssaludvital.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administración", description = "Endpoints para administración del sistema (solo administradores)")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private MedicoService medicoService;

    @Autowired
    private UserService userService;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Gestión de Pacientes
    @GetMapping("/pacientes")
    @Operation(summary = "Listar todos los pacientes", description = "Obtiene la lista completa de pacientes")
    public ResponseEntity<?> getAllPacientes() {
        List<Paciente> pacientes = pacienteService.findAll();
        return ResponseEntity.ok(new ApiResponse(true, "Pacientes obtenidos exitosamente", pacientes));
    }

    @PostMapping("/pacientes")
    @Operation(summary = "Registrar nuevo paciente", description = "Crea un nuevo paciente en el sistema")
    public ResponseEntity<?> crearPaciente(@Valid @RequestBody PacienteRequest request) {
        if (userService.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "El email ya está en uso"));
        }

        if (pacienteService.existsByNumeroIdentificacion(request.getNumeroIdentificacion())) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "El número de identificación ya está en uso"));
        }

        // Crear usuario
        User user = new User(request.getNombre(), request.getEmail(), request.getPassword());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        Role userRole = roleRepository.findByName(RoleName.ROLE_PACIENTE)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        user.setRoles(Collections.singleton(userRole));
        
        User savedUser = userService.save(user);

        // Crear paciente
        Paciente paciente = pacienteService.createPaciente(
                request.getNombre(),
                request.getNumeroIdentificacion(),
                request.getFechaNacimiento(),
                savedUser
        );

        return ResponseEntity.ok(new ApiResponse(true, "Paciente creado exitosamente", paciente));
    }

    @PutMapping("/pacientes/{id}")
    @Operation(summary = "Actualizar paciente", description = "Actualiza la información de un paciente")
    public ResponseEntity<?> actualizarPaciente(@PathVariable Long id, 
                                               @Valid @RequestBody PacienteUpdateRequest request) {
        Paciente paciente = pacienteService.updatePaciente(
                id,
                request.getNombre(),
                request.getNumeroIdentificacion(),
                request.getFechaNacimiento()
        );

        return ResponseEntity.ok(new ApiResponse(true, "Paciente actualizado exitosamente", paciente));
    }

    // Gestión de Médicos
    @PostMapping("/medicos")
    @Operation(summary = "Registrar nuevo médico", description = "Crea un nuevo médico en el sistema")
    public ResponseEntity<?> crearMedico(@Valid @RequestBody MedicoRequest request) {
        if (userService.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "El email ya está en uso"));
        }

        if (medicoService.existsByNumeroLicencia(request.getNumeroLicencia())) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "El número de licencia ya está en uso"));
        }

        // Crear usuario
        User user = new User(request.getNombre() + " " + request.getApellido(), 
                           request.getEmail(), request.getPassword());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        Role userRole = roleRepository.findByName(RoleName.ROLE_MEDICO)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        user.setRoles(Collections.singleton(userRole));
        
        User savedUser = userService.save(user);

        // Crear médico
        Medico medico = medicoService.createMedico(
                request.getNombre(),
                request.getApellido(),
                request.getNumeroLicencia(),
                request.getTelefono(),
                request.getEmail(),
                request.getEspecialidad(),
                request.getTarifaConsulta(),
                savedUser
        );

        return ResponseEntity.ok(new ApiResponse(true, "Médico creado exitosamente", medico));
    }

    @PutMapping("/medicos/{id}")
    @Operation(summary = "Actualizar médico", description = "Actualiza la información de un médico")
    public ResponseEntity<?> actualizarMedico(@PathVariable Long id, 
                                             @Valid @RequestBody MedicoUpdateRequest request) {
        Medico medico = medicoService.updateMedico(
                id,
                request.getNombre(),
                request.getApellido(),
                request.getNumeroLicencia(),
                request.getTelefono(),
                request.getEmail(),
                request.getEspecialidad(),
                request.getTarifaConsulta(),
                request.getEstado(),
                request.getDisponible()
        );

        return ResponseEntity.ok(new ApiResponse(true, "Médico actualizado exitosamente", medico));
    }

   
    

    

   
}