package com.vsiaf.api.repository;

import com.vsiaf.api.model.ActivoFijo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ActivoFijoRepository extends JpaRepository<ActivoFijo, Long> {
    Optional<ActivoFijo> findByCodigo(String codigo);

    Optional<ActivoFijo> findByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByResponsableId(Long responsableId);

    boolean existsByOficinaId(Long oficinaId);

    boolean existsByAuxiliarId(Long auxiliarId);

    List<ActivoFijo> findByResponsableId(Long responsableId);

    List<ActivoFijo> findByOficinaId(Long oficinaId);

    List<ActivoFijo> findByGrupoContableId(Long grupoContableId);

    List<ActivoFijo> findByEstado(String estado);

    List<ActivoFijo> findByEstadoRegistro(String estadoRegistro);

    List<ActivoFijo> findByUnidadIdOrderByIdDesc(Long unidadId);

    @Query("""
            SELECT a FROM ActivoFijo a
            WHERE (:unidadId IS NULL OR a.unidad.id = :unidadId)
              AND (:grupoId IS NULL OR a.grupoContable.id = :grupoId)
              AND (:auxiliarId IS NULL OR a.auxiliar.id = :auxiliarId)
              AND (:oficinaId IS NULL OR a.oficina.id = :oficinaId)
              AND (:responsableId IS NULL OR a.responsable.id = :responsableId)
              AND (:estadoRegistro IS NULL OR :estadoRegistro = '' OR UPPER(a.estadoRegistro) = UPPER(:estadoRegistro))
              AND (:codigo IS NULL OR :codigo = '' OR LOWER(a.codigo) LIKE LOWER(CONCAT('%', :codigo, '%')))
            ORDER BY a.id DESC
            """)
    List<ActivoFijo> buscarPorCriterios(
            @Param("unidadId") Long unidadId,
            @Param("grupoId") Long grupoId,
            @Param("auxiliarId") Long auxiliarId,
            @Param("oficinaId") Long oficinaId,
            @Param("responsableId") Long responsableId,
            @Param("estadoRegistro") String estadoRegistro,
            @Param("codigo") String codigo);
}