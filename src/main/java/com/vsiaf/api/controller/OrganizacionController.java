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
import java.util.Map;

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

    @PatchMapping("/oficinas/{id}/estado")
    @Operation(summary = "Activar o inactivar oficina")
    public ResponseEntity<OficinaDTO> cambiarEstadoOficina(@PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String estado = body != null ? body.get("estado") : "ACTIVO";
        return ResponseEntity.ok(organizacionService.cambiarEstadoOficina(id, estado));
    }

    @DeleteMapping("/oficinas/{id}")
    @Operation(summary = "Eliminar oficina")
    public ResponseEntity<Void> eliminarOficina(@PathVariable Long id) {
        organizacionService.eliminarOficina(id);
        return ResponseEntity.noContent().build();
    }

    // --- RESPONSABLES ---
    @GetMapping("/responsables")
    @Operation(summary = "Listar funcionarios responsables")
    public ResponseEntity<List<ResponsableDTO>> listarResponsables() {
        return ResponseEntity.ok(organizacionService.listarResponsables());
    }

    @GetMapping("/oficinas/{oficinaId}/responsables")
    @Operation(summary = "Listar responsables de una oficina")
    public ResponseEntity<List<ResponsableDTO>> listarResponsablesPorOficina(@PathVariable Long oficinaId) {
        return ResponseEntity.ok(organizacionService.listarResponsablesPorOficina(oficinaId));
    }

    @PostMapping("/responsables")
    @Operation(summary = "Registrar funcionario responsable")
    public ResponseEntity<ResponsableDTO> crearResponsable(@RequestBody ResponsableDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organizacionService.crearResponsable(dto));
    }

    @PutMapping("/responsables/{id}")
    @Operation(summary = "Modificar datos de un responsable")
    public ResponseEntity<ResponsableDTO> actualizarResponsable(
            @PathVariable Long id,
            @RequestBody ResponsableDTO dto) {
        return ResponseEntity.ok(organizacionService.actualizarResponsable(id, dto));
    }

    @PatchMapping("/responsables/{id}/estado")
    @Operation(summary = "Activar o inactivar responsable")
    public ResponseEntity<ResponsableDTO> cambiarEstadoResponsable(@PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String estado = body != null ? body.get("estado") : "ACTIVO";
        return ResponseEntity.ok(organizacionService.cambiarEstadoResponsable(id, estado));
    }
}