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
public class CatalogoContableService {

    private final GrupoContableRepository grupoRepository;
    private final AuxiliarRepository auxiliarRepository;

    public List<GrupoContableDTO> listarGrupos() {
        return grupoRepository.findAll().stream().map(this::toGrupoDTO).toList();
    }

    @Transactional
    public GrupoContableDTO crearGrupo(GrupoContableDTO dto) {
        GrupoContable g = GrupoContable.builder()
                .codigoGrupo(dto.getCodigoGrupo())
                .nombre(dto.getNombre())
                .vidaUtilAnios(dto.getVidaUtilAnios())
                .porcentajeDepreciacion(dto.getPorcentajeDepreciacion())
                .build();
        return toGrupoDTO(grupoRepository.save(g));
    }

    @Transactional
    public GrupoContableDTO actualizarGrupo(Long id, GrupoContableDTO dto) {
        GrupoContable g = grupoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grupo contable no encontrado con id: " + id));
        g.setCodigoGrupo(dto.getCodigoGrupo());
        g.setNombre(dto.getNombre());
        g.setVidaUtilAnios(dto.getVidaUtilAnios());
        g.setPorcentajeDepreciacion(dto.getPorcentajeDepreciacion());
        return toGrupoDTO(grupoRepository.save(g));
    }

    public List<AuxiliarDTO> listarAuxiliares() {
        return auxiliarRepository.findAll().stream().map(this::toAuxiliarDTO).toList();
    }

    @Transactional
    public AuxiliarDTO crearAuxiliar(AuxiliarDTO dto) {
        GrupoContable grupo = grupoRepository.findById(dto.getGrupoContableId())
                .orElseThrow(
                        () -> new RuntimeException("Grupo contable no encontrado con id: " + dto.getGrupoContableId()));
        Auxiliar a = Auxiliar.builder()
                .codigoAuxiliar(dto.getCodigoAuxiliar())
                .nombre(dto.getNombre())
                .grupoContable(grupo)
                .build();
        return toAuxiliarDTO(auxiliarRepository.save(a));
    }

    @Transactional
    public AuxiliarDTO actualizarAuxiliar(Long id, AuxiliarDTO dto) {
        Auxiliar a = auxiliarRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Auxiliar no encontrado con id: " + id));
        GrupoContable grupo = grupoRepository.findById(dto.getGrupoContableId())
                .orElseThrow(
                        () -> new RuntimeException("Grupo contable no encontrado con id: " + dto.getGrupoContableId()));
        a.setCodigoAuxiliar(dto.getCodigoAuxiliar());
        a.setNombre(dto.getNombre());
        a.setGrupoContable(grupo);
        return toAuxiliarDTO(auxiliarRepository.save(a));
    }

    private GrupoContableDTO toGrupoDTO(GrupoContable g) {
        return GrupoContableDTO.builder()
                .id(g.getId())
                .codigoGrupo(g.getCodigoGrupo())
                .nombre(g.getNombre())
                .vidaUtilAnios(g.getVidaUtilAnios())
                .porcentajeDepreciacion(g.getPorcentajeDepreciacion())
                .build();
    }

    private AuxiliarDTO toAuxiliarDTO(Auxiliar a) {
        return AuxiliarDTO.builder()
                .id(a.getId())
                .codigoAuxiliar(a.getCodigoAuxiliar())
                .nombre(a.getNombre())
                .grupoContableId(a.getGrupoContable().getId())
                .build();
    }
}