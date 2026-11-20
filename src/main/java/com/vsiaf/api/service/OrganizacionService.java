package com.vsiaf.api.service;

import com.vsiaf.api.dto.*;
import com.vsiaf.api.model.*;
import com.vsiaf.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizacionService {

    private final UnidadRepository unidadRepository;
    private final OficinaRepository oficinaRepository;
    private final ResponsableRepository responsableRepository;

    // --- UNIDADES ---
    public List<UnidadDTO> listarUnidades() {
        return unidadRepository.findAll().stream().map(this::toUnidadDTO).toList();
    }

    @Transactional
    public UnidadDTO crearUnidad(UnidadDTO dto) {
        Unidad u = Unidad.builder()
                .codigoEntidad(dto.getCodigoEntidad())
                .nombreEntidad(dto.getNombreEntidad())
                .sigla(dto.getSigla())
                .ciudad(dto.getCiudad())
                .gestionActual(dto.getGestionActual())
                .build();
        return toUnidadDTO(unidadRepository.save(u));
    }

    @Transactional
    public UnidadDTO actualizarUnidad(Long id, UnidadDTO dto) {
        Unidad u = unidadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Unidad no encontrada con id: " + id));
        u.setCodigoEntidad(dto.getCodigoEntidad());
        u.setNombreEntidad(dto.getNombreEntidad());
        u.setSigla(dto.getSigla());
        u.setCiudad(dto.getCiudad());
        u.setGestionActual(dto.getGestionActual());
        return toUnidadDTO(unidadRepository.save(u));
    }

    // --- OFICINAS ---
    public List<OficinaDTO> listarOficinas() {
        return oficinaRepository.findAll().stream().map(this::toOficinaDTO).toList();
    }

    @Transactional
    public OficinaDTO crearOficina(OficinaDTO dto) {
        Unidad unidad = unidadRepository.findById(dto.getUnidadId())
                .orElseThrow(() -> new RuntimeException("Unidad no encontrada con id: " + dto.getUnidadId()));
        Oficina o = Oficina.builder()
                .codigoOficina(dto.getCodigoOficina())
                .nombre(dto.getNombre())
                .unidad(unidad)
                .build();
        return toOficinaDTO(oficinaRepository.save(o));
    }

    @Transactional
    public OficinaDTO actualizarOficina(Long id, OficinaDTO dto) {
        Oficina o = oficinaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Oficina no encontrada con id: " + id));
        Unidad unidad = unidadRepository.findById(dto.getUnidadId())
                .orElseThrow(() -> new RuntimeException("Unidad no encontrada con id: " + dto.getUnidadId()));
        o.setCodigoOficina(dto.getCodigoOficina());
        o.setNombre(dto.getNombre());
        o.setUnidad(unidad);
        return toOficinaDTO(oficinaRepository.save(o));
    }

    // --- RESPONSABLES ---
    public List<ResponsableDTO> listarResponsables() {
        return responsableRepository.findAll().stream().map(this::toResponsableDTO).toList();
    }

    @Transactional
    public ResponsableDTO crearResponsable(ResponsableDTO dto) {
        Oficina oficina = oficinaRepository.findById(dto.getOficinaId())
                .orElseThrow(() -> new RuntimeException("Oficina no encontrada con id: " + dto.getOficinaId()));
        Responsable r = Responsable.builder()
                .ci(dto.getCi())
                .nombreCompleto(dto.getNombreCompleto())
                .cargo(dto.getCargo())
                .estado(dto.getEstado() != null ? dto.getEstado() : "ACTIVO")
                .oficina(oficina)
                .build();
        return toResponsableDTO(responsableRepository.save(r));
    }

    @Transactional
    public ResponsableDTO actualizarResponsable(Long id, ResponsableDTO dto) {
        Responsable r = responsableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Responsable no encontrado con id: " + id));
        Oficina oficina = oficinaRepository.findById(dto.getOficinaId())
                .orElseThrow(() -> new RuntimeException("Oficina no encontrada con id: " + dto.getOficinaId()));
        r.setCi(dto.getCi());
        r.setNombreCompleto(dto.getNombreCompleto());
        r.setCargo(dto.getCargo());
        r.setEstado(dto.getEstado());
        r.setOficina(oficina);
        return toResponsableDTO(responsableRepository.save(r));
    }

    private UnidadDTO toUnidadDTO(Unidad u) {
        return UnidadDTO.builder()
                .id(u.getId())
                .codigoEntidad(u.getCodigoEntidad())
                .nombreEntidad(u.getNombreEntidad())
                .sigla(u.getSigla())
                .ciudad(u.getCiudad())
                .gestionActual(u.getGestionActual())
                .build();
    }

    private OficinaDTO toOficinaDTO(Oficina o) {
        return OficinaDTO.builder()
                .id(o.getId())
                .codigoOficina(o.getCodigoOficina())
                .nombre(o.getNombre())
                .unidadId(o.getUnidad().getId())
                .build();
    }

    private ResponsableDTO toResponsableDTO(Responsable r) {
        return ResponsableDTO.builder()
                .id(r.getId())
                .ci(r.getCi())
                .nombreCompleto(r.getNombreCompleto())
                .cargo(r.getCargo())
                .estado(r.getEstado())
                .oficinaId(r.getOficina().getId())
                .build();
    }
}