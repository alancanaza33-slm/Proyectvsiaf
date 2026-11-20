package com.vsiaf.api.controller;

import com.vsiaf.api.dto.*;
import com.vsiaf.api.service.CatalogoContableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalogo")
@RequiredArgsConstructor
@Tag(name = "2. Grupos y Auxiliares", description = "Clasificador contable, vida útil y auxiliares de activos fijos")
public class CatalogoContableController {

    private final CatalogoContableService catalogoService;

    @GetMapping("/grupos")
    @Operation(summary = "Listar grupos contables")
    public ResponseEntity<List<GrupoContableDTO>> listarGrupos() {
        return ResponseEntity.ok(catalogoService.listarGrupos());
    }

    @PostMapping("/grupos")
    @Operation(summary = "Crear grupo contable")
    public ResponseEntity<GrupoContableDTO> crearGrupo(@RequestBody GrupoContableDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearGrupo(dto));
    }

    @PutMapping("/grupos/{id}")
    @Operation(summary = "Modificar grupo contable")
    public ResponseEntity<GrupoContableDTO> actualizarGrupo(@PathVariable Long id, @RequestBody GrupoContableDTO dto) {
        return ResponseEntity.ok(catalogoService.actualizarGrupo(id, dto));
    }

    @GetMapping("/auxiliares")
    @Operation(summary = "Listar auxiliares")
    public ResponseEntity<List<AuxiliarDTO>> listarAuxiliares() {
        return ResponseEntity.ok(catalogoService.listarAuxiliares());
    }

    @PostMapping("/auxiliares")
    @Operation(summary = "Crear auxiliar")
    public ResponseEntity<AuxiliarDTO> crearAuxiliar(@RequestBody AuxiliarDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearAuxiliar(dto));
    }

    @PutMapping("/auxiliares/{id}")
    @Operation(summary = "Modificar auxiliar")
    public ResponseEntity<AuxiliarDTO> actualizarAuxiliar(@PathVariable Long id, @RequestBody AuxiliarDTO dto) {
        return ResponseEntity.ok(catalogoService.actualizarAuxiliar(id, dto));
    }
}