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
                return activoRepository.findAll().stream()
                                .filter(a -> responsableId == null || (a.getResponsable() != null
                                                && responsableId.equals(a.getResponsable().getId())))
                                .filter(a -> oficinaId == null || (a.getOficina() != null
                                                && oficinaId.equals(a.getOficina().getId())))
                                .filter(a -> grupoId == null || (a.getGrupoContable() != null
                                                && grupoId.equals(a.getGrupoContable().getId())))
                                .filter(a -> estado == null || estado.isBlank()
                                                || (a.getEstado() != null && a.getEstado().equalsIgnoreCase(estado))
                                                || (a.getEstadoRegistro() != null
                                                                && a.getEstadoRegistro().equalsIgnoreCase(estado)))
                                .map(this::toDTO)
                                .toList();
        }

        public List<ActivoFijoDTO> buscarPorCriterios(
                        Long grupoId,
                        Long auxiliarId,
                        Long oficinaId,
                        Long responsableId,
                        String codigo,
                        BigDecimal costo,
                        String estadoRegistro) {

                String codigoBuscado = codigo != null ? codigo.trim().toLowerCase() : null;
                String estadoBuscado = estadoRegistro != null && !estadoRegistro.isBlank()
                                ? estadoRegistro.trim().toUpperCase()
                                : null;

                return activoRepository.findAll().stream()
                                .filter(a -> grupoId == null || (a.getGrupoContable() != null
                                                && grupoId.equals(a.getGrupoContable().getId())))
                                .filter(a -> auxiliarId == null || (a.getAuxiliar() != null
                                                && auxiliarId.equals(a.getAuxiliar().getId())))
                                .filter(a -> oficinaId == null || (a.getOficina() != null
                                                && oficinaId.equals(a.getOficina().getId())))
                                .filter(a -> responsableId == null || (a.getResponsable() != null
                                                && responsableId.equals(a.getResponsable().getId())))
                                .filter(a -> codigoBuscado == null || codigoBuscado.isEmpty()
                                                || (a.getCodigo() != null
                                                                && a.getCodigo().toLowerCase().contains(codigoBuscado))
                                                || (a.getCodigoAdi() != null && a.getCodigoAdi().toLowerCase()
                                                                .contains(codigoBuscado)))
                                .filter(a -> costo == null
                                                || (a.getCostoInicial() != null
                                                                && a.getCostoInicial().compareTo(costo) == 0))
                                .filter(a -> estadoBuscado == null
                                                || (a.getEstadoRegistro() != null
                                                                && a.getEstadoRegistro().trim().toUpperCase()
                                                                                .equals(estadoBuscado)))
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
                validarCodigoUnico(dto.getCodigo(), null);
                validarDatosCreacion(dto);

                Unidad unidad = buscarUnidad(dto.getUnidadId());
                GrupoContable grupo = buscarGrupo(dto.getGrupoContableId());
                Auxiliar auxiliar = buscarAuxiliar(dto.getAuxiliarId());
                Oficina oficina = buscarOficina(dto.getOficinaId());
                Responsable responsable = buscarResponsable(dto.getResponsableId());

                validarRelacionAuxiliarGrupo(auxiliar, grupo);

                LocalDate hoy = LocalDate.now();
                String usuario = limpiarTexto(dto.getUsuarioMod());

                ActivoFijo activo = ActivoFijo.builder()
                                .codigo(dto.getCodigo().trim())
                                .codigoAdi(limpiarTexto(dto.getCodigoAdi()))
                                .descripcion(dto.getDescripcion().trim())
                                .fechaIncorporacion(
                                                dto.getFechaIncorporacion() != null ? dto.getFechaIncorporacion() : hoy)
                                .costoInicial(dto.getCostoInicial())
                                .depAcumuladaInicial(dto.getDepAcumuladaInicial() != null ? dto.getDepAcumuladaInicial()
                                                : BigDecimal.ZERO)
                                .ufvInicial(dto.getUfvInicial())
                                .estado(normalizarEstadoBien(dto.getEstado()))
                                .estadoRegistro("ELABORADO")
                                .depreciar(dto.getDepreciar() != null ? dto.getDepreciar() : true)
                                .actualizar(dto.getActualizar() != null ? dto.getActualizar() : true)
                                .organismoFinanciador(dto.getOrganismoFinanciador().trim())
                                .rube(limpiarTexto(dto.getRube()))
                                .nroConvenio(limpiarTexto(dto.getNroConvenio()))
                                .observaciones(limpiarTexto(dto.getObservaciones()))
                                .usuarioMod(usuario != null ? usuario : "admin")
                                .fechaUltimaMod(hoy)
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

                if ("BAJA".equalsIgnoreCase(activo.getEstadoRegistro())) {
                        throw new IllegalStateException("No se puede modificar un activo fijo dado de baja.");
                }

                boolean esAprobado = "APROBADO".equalsIgnoreCase(activo.getEstadoRegistro());

                if (esAprobado) {
                        if (dto.getDescripcion() != null && !dto.getDescripcion().isBlank()) {
                                activo.setDescripcion(dto.getDescripcion().trim());
                        }
                        if (dto.getEstado() != null && !dto.getEstado().isBlank()) {
                                activo.setEstado(normalizarEstadoBien(dto.getEstado()));
                        }
                        if (dto.getObservaciones() != null) {
                                activo.setObservaciones(limpiarTexto(dto.getObservaciones()));
                        }
                        if (dto.getCodigoAdi() != null) {
                                activo.setCodigoAdi(limpiarTexto(dto.getCodigoAdi()));
                        }
                        if (dto.getRube() != null) {
                                activo.setRube(limpiarTexto(dto.getRube()));
                        }
                        if (dto.getOrganismoFinanciador() != null && !dto.getOrganismoFinanciador().isBlank()) {
                                activo.setOrganismoFinanciador(dto.getOrganismoFinanciador().trim());
                        }
                        if (dto.getNroConvenio() != null) {
                                activo.setNroConvenio(limpiarTexto(dto.getNroConvenio()));
                        }
                } else {
                        if (dto.getCodigo() != null && !dto.getCodigo().isBlank()
                                        && !dto.getCodigo().trim().equalsIgnoreCase(activo.getCodigo())) {
                                validarCodigoUnico(dto.getCodigo(), activo.getId());
                                activo.setCodigo(dto.getCodigo().trim());
                        }
                        if (dto.getCodigoAdi() != null) {
                                activo.setCodigoAdi(limpiarTexto(dto.getCodigoAdi()));
                        }
                        if (dto.getDescripcion() != null && !dto.getDescripcion().isBlank()) {
                                activo.setDescripcion(dto.getDescripcion().trim());
                        }
                        if (dto.getFechaIncorporacion() != null) {
                                activo.setFechaIncorporacion(dto.getFechaIncorporacion());
                        }
                        if (dto.getCostoInicial() != null) {
                                if (dto.getCostoInicial().compareTo(BigDecimal.ZERO) <= 0) {
                                        throw new IllegalArgumentException("El costo inicial debe ser mayor a cero.");
                                }
                                activo.setCostoInicial(dto.getCostoInicial());
                        }
                        if (dto.getDepAcumuladaInicial() != null) {
                                activo.setDepAcumuladaInicial(dto.getDepAcumuladaInicial());
                        }
                        if (dto.getUfvInicial() != null) {
                                activo.setUfvInicial(dto.getUfvInicial());
                        }
                        if (dto.getEstado() != null && !dto.getEstado().isBlank()) {
                                activo.setEstado(normalizarEstadoBien(dto.getEstado()));
                        }
                        if (dto.getDepreciar() != null) {
                                activo.setDepreciar(dto.getDepreciar());
                        }
                        if (dto.getActualizar() != null) {
                                activo.setActualizar(dto.getActualizar());
                        }
                        if (dto.getOrganismoFinanciador() != null && !dto.getOrganismoFinanciador().isBlank()) {
                                activo.setOrganismoFinanciador(dto.getOrganismoFinanciador().trim());
                        }
                        if (dto.getRube() != null) {
                                activo.setRube(limpiarTexto(dto.getRube()));
                        }
                        if (dto.getNroConvenio() != null) {
                                activo.setNroConvenio(limpiarTexto(dto.getNroConvenio()));
                        }
                        if (dto.getObservaciones() != null) {
                                activo.setObservaciones(limpiarTexto(dto.getObservaciones()));
                        }

                        if (dto.getUnidadId() != null) {
                                activo.setUnidad(buscarUnidad(dto.getUnidadId()));
                        }

                        GrupoContable grupoObjetivo = activo.getGrupoContable();
                        if (dto.getGrupoContableId() != null) {
                                grupoObjetivo = buscarGrupo(dto.getGrupoContableId());
                                activo.setGrupoContable(grupoObjetivo);
                        }

                        Auxiliar auxiliarObjetivo = activo.getAuxiliar();
                        if (dto.getAuxiliarId() != null) {
                                auxiliarObjetivo = buscarAuxiliar(dto.getAuxiliarId());
                                activo.setAuxiliar(auxiliarObjetivo);
                        }

                        if (grupoObjetivo != null && auxiliarObjetivo != null) {
                                validarRelacionAuxiliarGrupo(auxiliarObjetivo, grupoObjetivo);
                        }

                        if (dto.getOficinaId() != null) {
                                activo.setOficina(buscarOficina(dto.getOficinaId()));
                        }
                        if (dto.getResponsableId() != null) {
                                activo.setResponsable(buscarResponsable(dto.getResponsableId()));
                        }
                }

                if (dto.getUsuarioMod() != null && !dto.getUsuarioMod().isBlank()) {
                        activo.setUsuarioMod(dto.getUsuarioMod().trim());
                }
                activo.setFechaUltimaMod(LocalDate.now());

                return toDTO(activoRepository.save(activo));
        }

        @Transactional
        public ActivoFijoDTO aprobarActivo(Long id, String usuarioMod) {
                ActivoFijo activo = activoRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Activo fijo no encontrado con id: " + id));

                if ("BAJA".equalsIgnoreCase(activo.getEstadoRegistro())) {
                        throw new IllegalStateException("No se puede aprobar un activo dado de baja.");
                }
                if (activo.getOrganismoFinanciador() == null || activo.getOrganismoFinanciador().isBlank()) {
                        throw new IllegalStateException(
                                        "Debe seleccionar un Organismo Financiador antes de aprobar el activo.");
                }
                if (activo.getEstado() == null || activo.getEstado().isBlank()) {
                        throw new IllegalStateException(
                                        "Debe seleccionar el Estado del bien (BUENO, REGULAR o MALO) antes de aprobar.");
                }

                activo.setEstadoRegistro("APROBADO");
                if (usuarioMod != null && !usuarioMod.isBlank()) {
                        activo.setUsuarioMod(usuarioMod.trim());
                }
                activo.setFechaUltimaMod(LocalDate.now());
                return toDTO(activoRepository.save(activo));
        }

        @Transactional
        public void eliminarActivo(Long id) {
                ActivoFijo activo = activoRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Activo fijo no encontrado con id: " + id));

                if (!"ELABORADO".equalsIgnoreCase(activo.getEstadoRegistro())) {
                        throw new IllegalStateException("Solo se pueden eliminar activos fijos en estado ELABORADO.");
                }
                activoRepository.delete(activo);
        }

        @Transactional
        public ActivoFijoDTO asignarCustodia(Long id, AsignacionDTO dto) {
                ActivoFijo activo = activoRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Activo fijo no encontrado con id: " + id));
                if ("BAJA".equalsIgnoreCase(activo.getEstadoRegistro())) {
                        throw new IllegalStateException("No se puede transferir un activo dado de baja.");
                }

                Oficina oficina = buscarOficina(dto.getOficinaId());
                Responsable responsable = buscarResponsable(dto.getResponsableId());

                activo.setOficina(oficina);
                activo.setResponsable(responsable);
                if (dto.getObservaciones() != null) {
                        activo.setObservaciones(limpiarTexto(dto.getObservaciones()));
                }
                activo.setFechaUltimaMod(LocalDate.now());
                return toDTO(activoRepository.save(activo));
        }

        @Transactional
        public ActivoFijoDTO darDeBaja(Long id, BajaActivoDTO dto) {
                ActivoFijo activo = activoRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Activo fijo no encontrado con id: " + id));
                if ("BAJA".equalsIgnoreCase(activo.getEstadoRegistro())) {
                        throw new IllegalStateException("El activo fijo ya se encuentra dado de baja.");
                }

                activo.setEstadoRegistro("BAJA");
                activo.setFechaBaja(dto.getFechaBaja() != null ? dto.getFechaBaja() : LocalDate.now());
                activo.setMotivoBaja(limpiarTexto(dto.getMotivoBaja()));
                activo.setFechaUltimaMod(LocalDate.now());
                return toDTO(activoRepository.save(activo));
        }

        public DepreciacionResponseDTO calcularDepreciacion(Long id, BigDecimal ufvActual) {
                ActivoFijo activo = activoRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Activo fijo no encontrado con id: " + id));

                BigDecimal costo = activo.getCostoInicial() != null ? activo.getCostoInicial() : BigDecimal.ZERO;
                BigDecimal valorActualizado = costo;

                boolean debeActualizar = Boolean.TRUE.equals(activo.getActualizar());
                if (debeActualizar && ufvActual != null && activo.getUfvInicial() != null
                                && activo.getUfvInicial().compareTo(BigDecimal.ZERO) > 0) {
                        valorActualizado = costo.multiply(ufvActual)
                                        .divide(activo.getUfvInicial(), 2, RoundingMode.HALF_UP);
                }

                boolean debeDepreciar = Boolean.TRUE.equals(activo.getDepreciar());
                LocalDate fechaBase = activo.getFechaIncorporacion() != null ? activo.getFechaIncorporacion()
                                : LocalDate.now();
                long dias = Math.max(0, fechaBase.until(LocalDate.now()).getDays()
                                + (fechaBase.until(LocalDate.now()).toTotalMonths() * 30L));
                long aniosTranscurridos = Math.max(0, dias / 365);

                int vidaUtil = (activo.getGrupoContable() != null
                                && activo.getGrupoContable().getVidaUtilAnios() != null)
                                                ? Math.max(1, activo.getGrupoContable().getVidaUtilAnios())
                                                : 1;

                long aniosDepreciables = debeDepreciar ? Math.min(aniosTranscurridos, vidaUtil) : 0;

                BigDecimal depreciacionAnual = debeDepreciar
                                ? valorActualizado.divide(BigDecimal.valueOf(vidaUtil), 2, RoundingMode.HALF_UP)
                                : BigDecimal.ZERO;
                BigDecimal depreciacionAcumulada = depreciacionAnual
                                .multiply(BigDecimal.valueOf(aniosDepreciables))
                                .min(valorActualizado);
                BigDecimal valorNeto = valorActualizado.subtract(depreciacionAcumulada).max(BigDecimal.ZERO);

                return DepreciacionResponseDTO.builder()
                                .activoId(activo.getId())
                                .codigo(activo.getCodigo())
                                .descripcion(activo.getDescripcion())
                                .grupoContable(activo.getGrupoContable() != null ? activo.getGrupoContable().getNombre()
                                                : null)
                                .fechaIncorporacion(fechaBase)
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

        private Unidad buscarUnidad(Long id) {
                if (id == null || id <= 0) {
                        throw new IllegalArgumentException("Debe seleccionar una Unidad válida.");
                }
                return unidadRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Unidad no encontrada con id: " + id));
        }

        private GrupoContable buscarGrupo(Long id) {
                if (id == null || id <= 0) {
                        throw new IllegalArgumentException("Debe seleccionar un Grupo Contable válido.");
                }
                return grupoRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Grupo contable no encontrado con id: " + id));
        }

        private Auxiliar buscarAuxiliar(Long id) {
                if (id == null || id <= 0) {
                        throw new IllegalArgumentException("Debe seleccionar un Auxiliar válido.");
                }
                return auxiliarRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Auxiliar no encontrado con id: " + id));
        }

        private Oficina buscarOficina(Long id) {
                if (id == null || id <= 0) {
                        throw new IllegalArgumentException("Debe seleccionar una Oficina válida.");
                }
                return oficinaRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Oficina no encontrada con id: " + id));
        }

        private Responsable buscarResponsable(Long id) {
                if (id == null || id <= 0) {
                        throw new IllegalArgumentException("Debe seleccionar un Responsable válido.");
                }
                return responsableRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Responsable no encontrado con id: " + id));
        }

        private void validarCodigoUnico(String codigo, Long idActual) {
                if (codigo == null || codigo.isBlank()) {
                        throw new IllegalArgumentException("El código del activo fijo es obligatorio.");
                }
                String buscado = codigo.trim().toLowerCase();
                boolean duplicado = activoRepository.findAll().stream()
                                .filter(a -> a.getCodigo() != null)
                                .filter(a -> idActual == null || !a.getId().equals(idActual))
                                .anyMatch(a -> a.getCodigo().trim().toLowerCase().equals(buscado));
                if (duplicado) {
                        throw new IllegalStateException("Ya existe un activo fijo con el código: " + codigo.trim());
                }
        }

        private void validarDatosCreacion(ActivoFijoDTO dto) {
                if (dto.getDescripcion() == null || dto.getDescripcion().isBlank()) {
                        throw new IllegalArgumentException("La descripción del activo fijo es obligatoria.");
                }
                if (dto.getCostoInicial() == null || dto.getCostoInicial().compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException("El costo inicial debe ser mayor a cero.");
                }
                if (dto.getOrganismoFinanciador() == null || dto.getOrganismoFinanciador().isBlank()) {
                        throw new IllegalArgumentException("El Organismo Financiador es obligatorio.");
                }
                if (dto.getUnidadId() == null || dto.getGrupoContableId() == null || dto.getAuxiliarId() == null
                                || dto.getOficinaId() == null || dto.getResponsableId() == null) {
                        throw new IllegalArgumentException(
                                        "Debe seleccionar Unidad, Grupo Contable, Auxiliar, Oficina y Responsable.");
                }
        }

        private void validarRelacionAuxiliarGrupo(Auxiliar auxiliar, GrupoContable grupo) {
                if (auxiliar.getGrupoContable() != null && grupo.getId() != null
                                && !grupo.getId().equals(auxiliar.getGrupoContable().getId())) {
                        throw new IllegalStateException(
                                        "El auxiliar seleccionado no pertenece al grupo contable elegido.");
                }
        }

        private String normalizarEstadoBien(String estado) {
                if (estado == null || estado.isBlank()) {
                        return "BUENO";
                }
                String limpio = estado.trim().toUpperCase();
                if (!List.of("BUENO", "REGULAR", "MALO").contains(limpio)) {
                        throw new IllegalArgumentException("Estado del activo no válido. Use BUENO, REGULAR o MALO.");
                }
                return limpio;
        }

        private String limpiarTexto(String valor) {
                if (valor == null) {
                        return null;
                }
                String limpio = valor.trim();
                return limpio.isEmpty() ? null : limpio;
        }

        private ActivoFijoDTO toDTO(ActivoFijo a) {
                return ActivoFijoDTO.builder()
                                .id(a.getId())
                                .codigo(a.getCodigo())
                                .codigoAdi(a.getCodigoAdi())
                                .descripcion(a.getDescripcion())
                                .fechaIncorporacion(a.getFechaIncorporacion())
                                .costoInicial(a.getCostoInicial())
                                .depAcumuladaInicial(a.getDepAcumuladaInicial())
                                .ufvInicial(a.getUfvInicial())
                                .estado(a.getEstado())
                                .estadoRegistro(a.getEstadoRegistro())
                                .depreciar(a.getDepreciar())
                                .actualizar(a.getActualizar())
                                .organismoFinanciador(a.getOrganismoFinanciador())
                                .rube(a.getRube())
                                .nroConvenio(a.getNroConvenio())
                                .observaciones(a.getObservaciones())
                                .fechaBaja(a.getFechaBaja())
                                .disposicionRespaldo(a.getDisposicionRespaldo())
                                .motivoBaja(a.getMotivoBaja())
                                .usuarioMod(a.getUsuarioMod())
                                .fechaUltimaMod(a.getFechaUltimaMod())
                                .unidadId(a.getUnidad() != null ? a.getUnidad().getId() : null)
                                .grupoContableId(a.getGrupoContable() != null ? a.getGrupoContable().getId() : null)
                                .auxiliarId(a.getAuxiliar() != null ? a.getAuxiliar().getId() : null)
                                .oficinaId(a.getOficina() != null ? a.getOficina().getId() : null)
                                .responsableId(a.getResponsable() != null ? a.getResponsable().getId() : null)
                                .build();
        }
}