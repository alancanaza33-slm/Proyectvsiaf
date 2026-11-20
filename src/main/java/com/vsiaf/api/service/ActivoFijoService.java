package com.vsiaf.api.service;

import com.vsiaf.api.dto.*;
import com.vsiaf.api.model.*;
import com.vsiaf.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivoFijoService {

    private final ActivoFijoRepository activoRepository;
    private final UnidadRepository unidadRepository;
    private final GrupoContableRepository grupoRepository;
    private final AuxiliarRepository auxiliarRepository;
    private final OficinaRepository oficinaRepository;
    private final ResponsableRepository responsableRepository;

    public List<ActivoFijoDTO> listarActivos(Long responsableId, Long oficinaId, Long grupoId, String estado) {
        List<ActivoFijo> lista = activoRepository.findAll();
        return lista.stream()
                .filter(a -> responsableId == null || a.getResponsable().getId().equals(responsableId))
                .filter(a -> oficinaId == null || a.getOficina().getId().equals(oficinaId))
                .filter(a -> grupoId == null || a.getGrupoContable().getId().equals(grupoId))
                .filter(a -> estado == null || estado.isBlank() || a.getEstado().equalsIgnoreCase(estado))
                .map(this::toDTO)
                .toList();
    }

    public ActivoFijoDTO obtenerPorId(Long id) {
        ActivoFijo a = activoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activo fijo no encontrado con id: " + id));
        return toDTO(a);
    }

    @Transactional
    public ActivoFijoDTO crearActivo(ActivoFijoDTO dto) {
        Unidad unidad = unidadRepository.findById(dto.getUnidadId())
                .orElseThrow(() -> new RuntimeException("Unidad no encontrada"));
        GrupoContable grupo = grupoRepository.findById(dto.getGrupoContableId())
                .orElseThrow(() -> new RuntimeException("Grupo contable no encontrado"));
        Auxiliar auxiliar = auxiliarRepository.findById(dto.getAuxiliarId())
                .orElseThrow(() -> new RuntimeException("Auxiliar no encontrado"));
        Oficina oficina = oficinaRepository.findById(dto.getOficinaId())
                .orElseThrow(() -> new RuntimeException("Oficina no encontrada"));
        Responsable responsable = responsableRepository.findById(dto.getResponsableId())
                .orElseThrow(() -> new RuntimeException("Responsable no encontrado"));

        ActivoFijo activo = ActivoFijo.builder()
                .codigo(dto.getCodigo())
                .descripcion(dto.getDescripcion())
                .fechaIncorporacion(dto.getFechaIncorporacion() != null ? dto.getFechaIncorporacion() : LocalDate.now())
                .costoInicial(dto.getCostoInicial())
                .ufvInicial(dto.getUfvInicial())
                .estado(dto.getEstado() != null ? dto.getEstado() : "BUENO")
                .observaciones(dto.getObservaciones())
                .unidad(unidad)
                .grupoContable(grupo)
                .auxiliar(auxiliar)
                .oficina(oficina)
                .responsable(responsable)
                .build();

        return toDTO(activoRepository.save(activo));
    }

    @Transactional
    public ActivoFijoDTO modificarActivo(Long id, ActivoFijoDTO dto) {
        ActivoFijo activo = activoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activo fijo no encontrado con id: " + id));

        if (dto.getCodigo() != null)
            activo.setCodigo(dto.getCodigo());
        if (dto.getDescripcion() != null)
            activo.setDescripcion(dto.getDescripcion());
        if (dto.getFechaIncorporacion() != null)
            activo.setFechaIncorporacion(dto.getFechaIncorporacion());
        if (dto.getCostoInicial() != null)
            activo.setCostoInicial(dto.getCostoInicial());
        if (dto.getUfvInicial() != null)
            activo.setUfvInicial(dto.getUfvInicial());
        if (dto.getEstado() != null)
            activo.setEstado(dto.getEstado());
        if (dto.getObservaciones() != null)
            activo.setObservaciones(dto.getObservaciones());

        if (dto.getUnidadId() != null) {
            activo.setUnidad(unidadRepository.findById(dto.getUnidadId())
                    .orElseThrow(() -> new RuntimeException("Unidad no encontrada")));
        }
        if (dto.getGrupoContableId() != null) {
            activo.setGrupoContable(grupoRepository.findById(dto.getGrupoContableId())
                    .orElseThrow(() -> new RuntimeException("Grupo contable no encontrado")));
        }
        if (dto.getAuxiliarId() != null) {
            activo.setAuxiliar(auxiliarRepository.findById(dto.getAuxiliarId())
                    .orElseThrow(() -> new RuntimeException("Auxiliar no encontrado")));
        }
        if (dto.getOficinaId() != null) {
            activo.setOficina(oficinaRepository.findById(dto.getOficinaId())
                    .orElseThrow(() -> new RuntimeException("Oficina no encontrada")));
        }
        if (dto.getResponsableId() != null) {
            activo.setResponsable(responsableRepository.findById(dto.getResponsableId())
                    .orElseThrow(() -> new RuntimeException("Responsable no encontrado")));
        }

        return toDTO(activoRepository.save(activo));
    }

    @Transactional
    public ActivoFijoDTO asignarCustodia(Long id, AsignacionDTO dto) {
        ActivoFijo activo = activoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activo fijo no encontrado con id: " + id));
        Oficina oficina = oficinaRepository.findById(dto.getOficinaId())
                .orElseThrow(() -> new RuntimeException("Oficina no encontrada"));
        Responsable responsable = responsableRepository.findById(dto.getResponsableId())
                .orElseThrow(() -> new RuntimeException("Responsable no encontrado"));

        activo.setOficina(oficina);
        activo.setResponsable(responsable);
        if (dto.getObservaciones() != null) {
            activo.setObservaciones(dto.getObservaciones());
        }
        return toDTO(activoRepository.save(activo));
    }

    @Transactional
    public ActivoFijoDTO darDeBaja(Long id, BajaActivoDTO dto) {
        ActivoFijo activo = activoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activo fijo no encontrado con id: " + id));
        activo.setEstado("BAJA");
        activo.setFechaBaja(dto.getFechaBaja() != null ? dto.getFechaBaja() : LocalDate.now());
        activo.setMotivoBaja(dto.getMotivoBaja());
        return toDTO(activoRepository.save(activo));
    }

    public DepreciacionResponseDTO calcularDepreciacion(Long id, BigDecimal ufvActual) {
        ActivoFijo activo = activoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activo fijo no encontrado con id: " + id));

        BigDecimal costo = activo.getCostoInicial() != null ? activo.getCostoInicial() : BigDecimal.ZERO;
        BigDecimal valorActualizado = costo;

        if (ufvActual != null && activo.getUfvInicial() != null
                && activo.getUfvInicial().compareTo(BigDecimal.ZERO) > 0) {
            valorActualizado = costo.multiply(ufvActual)
                    .divide(activo.getUfvInicial(), 2, RoundingMode.HALF_UP);
        }

        long dias = ChronoUnit.DAYS.between(activo.getFechaIncorporacion(), LocalDate.now());
        long aniosTranscurridos = Math.max(0, dias / 365);
        int vidaUtil = Math.max(1, activo.getGrupoContable().getVidaUtilAnios());
        long aniosDepreciables = Math.min(aniosTranscurridos, vidaUtil);

        BigDecimal depreciacionAnual = valorActualizado
                .divide(BigDecimal.valueOf(vidaUtil), 2, RoundingMode.HALF_UP);
        BigDecimal depreciacionAcumulada = depreciacionAnual
                .multiply(BigDecimal.valueOf(aniosDepreciables))
                .min(valorActualizado);
        BigDecimal valorNeto = valorActualizado.subtract(depreciacionAcumulada).max(BigDecimal.ZERO);

        return DepreciacionResponseDTO.builder()
                .activoId(activo.getId())
                .codigo(activo.getCodigo())
                .descripcion(activo.getDescripcion())
                .grupoContable(activo.getGrupoContable().getNombre())
                .fechaIncorporacion(activo.getFechaIncorporacion())
                .aniosTranscurridos(aniosTranscurridos)
                .vidaUtilAnios(vidaUtil)
                .costoInicial(costo)
                .ufvInicial(activo.getUfvInicial())
                .ufvActual(ufvActual)
                .valorActualizadoUfv(valorActualizado)
                .depreciacionAcumulada(depreciacionAcumulada)
                .valorNetoEnLibros(valorNeto)
                .build();
    }

    public List<ActivoFijoDTO> hojaDeCargo(Long responsableId) {
        return activoRepository.findByResponsableId(responsableId).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<DepreciacionResponseDTO> reporteDepreciacionGeneral(BigDecimal ufvActual) {
        return activoRepository.findAll().stream()
                .map(a -> calcularDepreciacion(a.getId(), ufvActual))
                .toList();
    }

    private ActivoFijoDTO toDTO(ActivoFijo a) {
        return ActivoFijoDTO.builder()
                .id(a.getId())
                .codigo(a.getCodigo())
                .descripcion(a.getDescripcion())
                .fechaIncorporacion(a.getFechaIncorporacion())
                .costoInicial(a.getCostoInicial())
                .ufvInicial(a.getUfvInicial())
                .estado(a.getEstado())
                .observaciones(a.getObservaciones())
                .fechaBaja(a.getFechaBaja())
                .motivoBaja(a.getMotivoBaja())
                .unidadId(a.getUnidad().getId())
                .grupoContableId(a.getGrupoContable().getId())
                .auxiliarId(a.getAuxiliar().getId())
                .oficinaId(a.getOficina().getId())
                .responsableId(a.getResponsable().getId())
                .build();
    }
}