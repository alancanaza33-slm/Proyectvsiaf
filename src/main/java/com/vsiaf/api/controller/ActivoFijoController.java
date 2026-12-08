package com.vsiaf.api.controller;

import com.vsiaf.api.dto.*;
import com.vsiaf.api.service.ActivoFijoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/activos")
@RequiredArgsConstructor
@Tag(name = "3. Activos Fijos y Reportes", description = "Alta, modificación, aprobación, custodia, baja, depreciación UFV y reportes VSIAF")
public class ActivoFijoController {

    private final ActivoFijoService activoService;

    @GetMapping
    @Operation(summary = "Listar / consultar activos fijos con filtros opcionales")
    public ResponseEntity<List<ActivoFijoDTO>> listarActivos(
            @RequestParam(required = false) Long responsableId,
            @RequestParam(required = false) Long oficinaId,
            @RequestParam(required = false) Long grupoId,
            @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(activoService.listarActivos(responsableId, oficinaId, grupoId, estado));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar activos fijos por criterios múltiples (Grupo, Auxiliar, Oficina, Responsable, Código, Costo y Estado)")
    public ResponseEntity<List<ActivoFijoDTO>> buscarPorCriterios(
            @RequestParam(required = false) Long grupoId,
            @RequestParam(required = false) Long auxiliarId,
            @RequestParam(required = false) Long oficinaId,
            @RequestParam(required = false) Long responsableId,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) BigDecimal costo,
            @RequestParam(required = false) String estadoRegistro) {
        return ResponseEntity.ok(
                activoService.buscarPorCriterios(
                        grupoId, auxiliarId, oficinaId, responsableId, codigo, costo, estadoRegistro));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un activo fijo por ID")
    public ResponseEntity<ActivoFijoDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(activoService.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Registrar alta de activo fijo en estado ELABORADO")
    public ResponseEntity<ActivoFijoDTO> crearActivo(@RequestBody ActivoFijoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(activoService.crearActivo(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modificar datos de un activo fijo (restringido si está APROBADO)")
    public ResponseEntity<ActivoFijoDTO> modificarActivo(@PathVariable Long id, @RequestBody ActivoFijoDTO dto) {
        return ResponseEntity.ok(activoService.modificarActivo(id, dto));
    }

    @PatchMapping("/{id}/aprobar")
    @Operation(summary = "Aprobar un activo fijo (pasa de ELABORADO a APROBADO)")
    public ResponseEntity<ActivoFijoDTO> aprobarActivo(
            @PathVariable Long id,
            @RequestParam(required = false) String usuarioMod) {
        return ResponseEntity.ok(activoService.aprobarActivo(id, usuarioMod));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un activo fijo (solo permitido en estado ELABORADO)")
    public ResponseEntity<Void> eliminarActivo(@PathVariable Long id) {
        activoService.eliminarActivo(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/asignar")
    @Operation(summary = "Asignar o transferir custodia y oficina del activo")
    public ResponseEntity<ActivoFijoDTO> asignarCustodia(@PathVariable Long id, @RequestBody AsignacionDTO dto) {
        return ResponseEntity.ok(activoService.asignarCustodia(id, dto));
    }

    @PatchMapping("/{id}/baja")
    @Operation(summary = "Dar de baja un activo fijo")
    public ResponseEntity<ActivoFijoDTO> darDeBaja(@PathVariable Long id, @RequestBody BajaActivoDTO dto) {
        return ResponseEntity.ok(activoService.darDeBaja(id, dto));
    }

    @GetMapping("/{id}/depreciacion")
    @Operation(summary = "Calcular actualización por UFV y depreciación de un activo")
    public ResponseEntity<DepreciacionResponseDTO> calcularDepreciacion(
            @PathVariable Long id,
            @RequestParam(required = false) BigDecimal ufvActual) {
        return ResponseEntity.ok(activoService.calcularDepreciacion(id, ufvActual));
    }

    @GetMapping("/reportes/hoja-cargo/{responsableId}")
    @Operation(summary = "Reporte Hoja de Cargo por funcionario responsable")
    public ResponseEntity<List<ActivoFijoDTO>> hojaDeCargo(@PathVariable Long responsableId) {
        return ResponseEntity.ok(activoService.hojaDeCargo(responsableId));
    }

    @GetMapping("/reportes/depreciacion-general")
    @Operation(summary = "Reporte general de depreciación y actualización UFV")
    public ResponseEntity<List<DepreciacionResponseDTO>> reporteDepreciacionGeneral(
            @RequestParam(required = false) BigDecimal ufvActual) {
        return ResponseEntity.ok(activoService.reporteDepreciacionGeneral(ufvActual));
    }
}