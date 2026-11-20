package com.vsiaf.api.controller;

import com.vsiaf.api.dto.*;
import com.vsiaf.api.service.OrganizacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizacion")
@RequiredArgsConstructor
@Tag(name = "1. Unidades, Oficinas y Responsables", description = "Gestión organizacional y custodios del VSIAF")
public class OrganizacionController {

    private final OrganizacionService organizacionService;

    // --- UNIDADES ---
    @GetMapping("/unidades")
    @Operation(summary = "Listar unidades / entidades")
    public ResponseEntity<List<UnidadDTO>> listarUnidades() {
        return ResponseEntity.ok(organizacionService.listarUnidades());
    }

    @PostMapping("/unidades")
    @Operation(summary = "Crear unidad / entidad")
    public ResponseEntity<UnidadDTO> crearUnidad(@RequestBody UnidadDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organizacionService.crearUnidad(dto));
    }

    @PutMapping("/unidades/{id}")
    @Operation(summary = "Modificar datos de una unidad")
    public ResponseEntity<UnidadDTO> actualizarUnidad(@PathVariable Long id, @RequestBody UnidadDTO dto) {
        return ResponseEntity.ok(organizacionService.actualizarUnidad(id, dto));
    }

    // --- OFICINAS ---
    @GetMapping("/oficinas")
    @Operation(summary = "Listar oficinas")
    public ResponseEntity<List<OficinaDTO>> listarOficinas() {
        return ResponseEntity.ok(organizacionService.listarOficinas());
    }

    @PostMapping("/oficinas")
    @Operation(summary = "Crear oficina")
    public ResponseEntity<OficinaDTO> crearOficina(@RequestBody OficinaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organizacionService.crearOficina(dto));
    }

    @PutMapping("/oficinas/{id}")
    @Operation(summary = "Modificar oficina")
    public ResponseEntity<OficinaDTO> actualizarOficina(@PathVariable Long id, @RequestBody OficinaDTO dto) {
        return ResponseEntity.ok(organizacionService.actualizarOficina(id, dto));
    }

    // --- RESPONSABLES ---
    @GetMapping("/responsables")
    @Operation(summary = "Listar funcionarios responsables")
    public ResponseEntity<List<ResponsableDTO>> listarResponsables() {
        return ResponseEntity.ok(organizacionService.listarResponsables());
    }

    @PostMapping("/responsables")
    @Operation(summary = "Registrar funcionario responsable")
    public ResponseEntity<ResponsableDTO> crearResponsable(@RequestBody ResponsableDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organizacionService.crearResponsable(dto));
    }

    @PutMapping("/responsables/{id}")
    @Operation(summary = "Modificar datos de un responsable")
    public ResponseEntity<ResponsableDTO> actualizarResponsable(@PathVariable Long id,
            @RequestBody ResponsableDTO dto) {
        return ResponseEntity.ok(organizacionService.actualizarResponsable(id, dto));
    }
}