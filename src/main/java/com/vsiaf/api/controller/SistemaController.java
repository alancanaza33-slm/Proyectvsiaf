package com.vsiaf.api.controller;

import com.vsiaf.api.dto.LoginRequestDTO;
import com.vsiaf.api.dto.UsuarioDTO;
import com.vsiaf.api.service.SistemaAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sistema")
@Tag(name = "4. Administracion, Sesion y Base de Datos", description = "Usuarios, inicio de sesion, localizacion y respaldo")
public class SistemaController {

    private final SistemaAdminService sistemaService;

    public SistemaController(SistemaAdminService sistemaService) {
        this.sistemaService = sistemaService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion en el sistema")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(sistemaService.login(request));
    }

    @GetMapping("/usuarios")
    @Operation(summary = "Listar usuarios / administradores")
    public ResponseEntity<List<UsuarioDTO>> listarUsuarios() {
        return ResponseEntity.ok(sistemaService.listarUsuarios());
    }

    @PostMapping("/usuarios")
    @Operation(summary = "Crear usuario / administrador")
    public ResponseEntity<UsuarioDTO> crearUsuario(@RequestBody UsuarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sistemaService.crearUsuario(dto));
    }

    @PutMapping("/usuarios/{id}")
    @Operation(summary = "Modificar usuario / administrador")
    public ResponseEntity<UsuarioDTO> actualizarUsuario(@PathVariable Long id, @RequestBody UsuarioDTO dto) {
        return ResponseEntity.ok(sistemaService.actualizarUsuario(id, dto));
    }

    @GetMapping("/localizacion-bd")
    @Operation(summary = "Consultar localizacion y estadisticas de la base de datos")
    public ResponseEntity<?> localizarBaseDatos() {
        return ResponseEntity.ok(sistemaService.localizarBaseDatos());
    }

    @GetMapping("/respaldo-bd")
    @Operation(summary = "Generar respaldo JSON de los datos del sistema")
    public ResponseEntity<?> generarRespaldo() {
        return ResponseEntity.ok(sistemaService.generarRespaldoJson());
    }
}
