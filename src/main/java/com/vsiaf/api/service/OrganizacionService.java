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
    private final ActivoFijoRepository activoFijoRepository;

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
        validarNombreOficinaUnico(dto.getNombre(), null);
        Unidad unidad = unidadRepository.findById(dto.getUnidadId())
                .orElseThrow(() -> new RuntimeException("Unidad no encontrada con id: " + dto.getUnidadId()));
        Oficina o = Oficina.builder()
                .codigoOficina(dto.getCodigoOficina())
                .nombre(dto.getNombre())
                .observacion(dto.getObservacion())
                .estado(dto.getEstado() != null && !dto.getEstado().isBlank() ? dto.getEstado().toUpperCase()
                        : "ACTIVO")
                .unidad(unidad)
                .build();
        return toOficinaDTO(oficinaRepository.save(o));
    }

    private void validarNombreOficinaUnico(String nombre, Long idActual) {
        if (nombre == null || nombre.isBlank()) {
            return;
        }
        String nombreBuscado = nombre.trim().toLowerCase();
        boolean existeDuplicado = oficinaRepository.findAll().stream()
                .filter(o -> o.getNombre() != null)
                .filter(o -> idActual == null || !o.getId().equals(idActual))
                .anyMatch(o -> o.getNombre().trim().toLowerCase().equals(nombreBuscado));

        if (existeDuplicado) {
            throw new IllegalStateException("Ya existe una oficina con el nombre: " + nombre.trim());
        }
    }

    @Transactional
    public OficinaDTO actualizarOficina(Long id, OficinaDTO dto) {
        validarNombreOficinaUnico(dto.getNombre(), id);
        Oficina o = oficinaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Oficina no encontrada con id: " + id));
        Unidad unidad = unidadRepository.findById(dto.getUnidadId())
                .orElseThrow(() -> new RuntimeException("Unidad no encontrada con id: " + dto.getUnidadId()));

        String nuevoEstado = dto.getEstado() != null && !dto.getEstado().isBlank()
                ? dto.getEstado().toUpperCase()
                : o.getEstado();

        validarCambioEstadoOficina(id, nuevoEstado);

        o.setCodigoOficina(dto.getCodigoOficina());
        o.setNombre(dto.getNombre());
        o.setObservacion(dto.getObservacion());
        o.setEstado(nuevoEstado);
        o.setUnidad(unidad);
        return toOficinaDTO(oficinaRepository.save(o));
    }

    @Transactional
    public OficinaDTO cambiarEstadoOficina(Long id, String estado) {
        Oficina o = oficinaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Oficina no encontrada con id: " + id));
        String nuevoEstado = estado != null ? estado.toUpperCase() : "ACTIVO";
        validarCambioEstadoOficina(id, nuevoEstado);
        o.setEstado(nuevoEstado);
        return toOficinaDTO(oficinaRepository.save(o));
    }

    @Transactional
    public void eliminarOficina(Long id) {
        if (responsableRepository.existsByOficinaId(id)) {
            throw new IllegalStateException("No se puede eliminar la oficina porque tiene responsables asociados.");
        }
        if (!activoFijoRepository.findByOficinaId(id).isEmpty()) {
            throw new IllegalStateException("No se puede eliminar la oficina porque tiene activos fijos asociados.");
        }
        oficinaRepository.deleteById(id);
    }

    private void validarCambioEstadoOficina(Long id, String nuevoEstado) {
        if ("INACTIVO".equals(nuevoEstado)) {
            if (responsableRepository.existsByOficinaIdAndEstado(id, "ACTIVO")) {
                throw new IllegalStateException("No se puede inactivar la oficina porque tiene responsables activos.");
            }
            if (!activoFijoRepository.findByOficinaId(id).isEmpty()) {
                throw new IllegalStateException(
                        "No se puede inactivar la oficina porque tiene activos fijos asociados.");
            }
        }
    }

    // --- RESPONSABLES ---
    public List<ResponsableDTO> listarResponsables() {
        return responsableRepository.findAll().stream().map(this::toResponsableDTO).toList();
    }

    public List<ResponsableDTO> listarResponsablesPorOficina(Long oficinaId) {
        return responsableRepository.findByOficinaIdOrderByIdAsc(oficinaId)
                .stream()
                .map(this::toResponsableDTO)
                .toList();
    }

    @Transactional
    public ResponsableDTO crearResponsable(ResponsableDTO dto) {
        Oficina oficina = oficinaRepository.findById(dto.getOficinaId())
                .orElseThrow(() -> new RuntimeException("Oficina no encontrada con id: " + dto.getOficinaId()));
        Responsable r = Responsable.builder()
                .codigoResponsable(dto.getCodigoResponsable())
                .ci(dto.getCi())
                .expedido(dto.getExpedido())
                .nombreCompleto(dto.getNombreCompleto())
                .cargo(dto.getCargo())
                .observacion(dto.getObservacion())
                .usuarioMod(dto.getUsuarioMod())
                .estado(dto.getEstado() != null && !dto.getEstado().isBlank() ? dto.getEstado().toUpperCase()
                        : "ACTIVO")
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

        String nuevoEstado = dto.getEstado() != null && !dto.getEstado().isBlank()
                ? dto.getEstado().toUpperCase()
                : r.getEstado();

        if ("INACTIVO".equals(nuevoEstado) && activoFijoRepository.existsByResponsableId(id)) {
            throw new IllegalStateException("No se puede inactivar el responsable ya que tiene activos relacionados.");
        }

        String codigoFinal = (dto.getCodigoResponsable() != null && !dto.getCodigoResponsable().isBlank())
                ? dto.getCodigoResponsable()
                : r.getCodigoResponsable();

        r.setCodigoResponsable(codigoFinal);
        r.setCi(dto.getCi());
        r.setExpedido(dto.getExpedido());
        r.setNombreCompleto(dto.getNombreCompleto());
        r.setCargo(dto.getCargo());
        r.setObservacion(dto.getObservacion());
        if (dto.getUsuarioMod() != null && !dto.getUsuarioMod().isBlank()) {
            r.setUsuarioMod(dto.getUsuarioMod());
        }
        r.setEstado(nuevoEstado);
        r.setOficina(oficina);
        return toResponsableDTO(responsableRepository.save(r));
    }

    @Transactional
    public ResponsableDTO cambiarEstadoResponsable(Long id, String estado) {
        Responsable r = responsableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Responsable no encontrado con id: " + id));
        String nuevoEstado = estado != null ? estado.toUpperCase() : "ACTIVO";
        if ("INACTIVO".equals(nuevoEstado) && activoFijoRepository.existsByResponsableId(id)) {
            throw new IllegalStateException("No se puede inactivar el responsable ya que tiene activos relacionados.");
        }
        r.setEstado(nuevoEstado);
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
                .observacion(o.getObservacion())
                .usuarioMod(o.getUsuarioMod())
                .fechaUltimaMod(o.getFechaUltimaMod())
                .estado(o.getEstado())
                .unidadId(o.getUnidad().getId())
                .build();
    }

    private ResponsableDTO toResponsableDTO(Responsable r) {
        return ResponsableDTO.builder()
                .id(r.getId())
                .codigoResponsable(r.getCodigoResponsable())
                .ci(r.getCi())
                .expedido(r.getExpedido())
                .nombreCompleto(r.getNombreCompleto())
                .cargo(r.getCargo())
                .observacion(r.getObservacion())
                .usuarioMod(r.getUsuarioMod())
                .fechaUltimaMod(r.getFechaUltimaMod())
                .estado(r.getEstado())
                .oficinaId(r.getOficina().getId())
                .build();
    }

}