package com.vsiaf.api.service;

import com.vsiaf.api.dto.LoginRequestDTO;
import com.vsiaf.api.dto.UsuarioDTO;
import com.vsiaf.api.model.Usuario;
import com.vsiaf.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SistemaAdminService {

    private final UsuarioRepository usuarioRepository;
    private final UnidadRepository unidadRepository;
    private final OficinaRepository oficinaRepository;
    private final ResponsableRepository responsableRepository;
    private final GrupoContableRepository grupoRepository;
    private final AuxiliarRepository auxiliarRepository;
    private final ActivoFijoRepository activoRepository;

    @Value("${spring.datasource.url:desconocida}")
    private String dbUrl;

    public List<UsuarioDTO> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(u -> UsuarioDTO.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .nombreCompleto(u.getNombreCompleto())
                        .rol(u.getRol())
                        .activo(u.getActivo())
                        .build())
                .toList();
    }

    @Transactional
    public UsuarioDTO crearUsuario(UsuarioDTO dto) {
        Usuario u = Usuario.builder()
                .username(dto.getUsername())
                .password(dto.getPassword())
                .nombreCompleto(dto.getNombreCompleto())
                .rol(dto.getRol() != null ? dto.getRol() : "OPERADOR")
                .activo(dto.getActivo() != null ? dto.getActivo() : true)
                .build();
        Usuario guardado = usuarioRepository.save(u);
        return UsuarioDTO.builder()
                .id(guardado.getId())
                .username(guardado.getUsername())
                .nombreCompleto(guardado.getNombreCompleto())
                .rol(guardado.getRol())
                .activo(guardado.getActivo())
                .build();
    }

    @Transactional
    public UsuarioDTO actualizarUsuario(Long id, UsuarioDTO dto) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        if (dto.getUsername() != null)
            u.setUsername(dto.getUsername());
        if (dto.getPassword() != null && !dto.getPassword().isBlank())
            u.setPassword(dto.getPassword());
        if (dto.getNombreCompleto() != null)
            u.setNombreCompleto(dto.getNombreCompleto());
        if (dto.getRol() != null)
            u.setRol(dto.getRol());
        if (dto.getActivo() != null)
            u.setActivo(dto.getActivo());
        Usuario guardado = usuarioRepository.save(u);
        return UsuarioDTO.builder()
                .id(guardado.getId())
                .username(guardado.getUsername())
                .nombreCompleto(guardado.getNombreCompleto())
                .rol(guardado.getRol())
                .activo(guardado.getActivo())
                .build();
    }

    public Map<String, Object> login(LoginRequestDTO request) {
        Usuario u = usuarioRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        if (!Boolean.TRUE.equals(u.getActivo())) {
            throw new RuntimeException("Usuario inactivo");
        }
        if (!u.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("Credenciales inválidas");
        }
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("autenticado", true);
        resp.put("usuario", u.getUsername());
        resp.put("nombreCompleto", u.getNombreCompleto());
        resp.put("rol", u.getRol());
        resp.put("fechaIngreso", LocalDateTime.now());
        return resp;
    }

    public Map<String, Object> localizarBaseDatos() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("motor", "PostgreSQL");
        info.put("urlConexion", dbUrl);
        info.put("totalUnidades", unidadRepository.count());
        info.put("totalOficinas", oficinaRepository.count());
        info.put("totalResponsables", responsableRepository.count());
        info.put("totalGruposContables", grupoRepository.count());
        info.put("totalAuxiliares", auxiliarRepository.count());
        info.put("totalActivosFijos", activoRepository.count());
        info.put("totalUsuarios", usuarioRepository.count());
        return info;
    }

    public Map<String, Object> generarRespaldoJson() {
        Map<String, Object> respaldo = new LinkedHashMap<>();
        respaldo.put("fechaRespaldo", LocalDateTime.now());
        respaldo.put("unidades", unidadRepository.findAll());
        respaldo.put("oficinas", oficinaRepository.findAll());
        respaldo.put("responsables", responsableRepository.findAll());
        respaldo.put("gruposContables", grupoRepository.findAll());
        respaldo.put("auxiliares", auxiliarRepository.findAll());
        respaldo.put("activosFijos", activoRepository.findAll());
        return respaldo;
    }
}