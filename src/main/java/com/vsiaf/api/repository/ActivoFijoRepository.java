package com.vsiaf.api.repository;

import com.vsiaf.api.model.ActivoFijo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ActivoFijoRepository extends JpaRepository<ActivoFijo, Long> {
    Optional<ActivoFijo> findByCodigo(String codigo);

    boolean existsByResponsableId(Long responsableId);

    List<ActivoFijo> findByResponsableId(Long responsableId);

    List<ActivoFijo> findByOficinaId(Long oficinaId);

    List<ActivoFijo> findByGrupoContableId(Long grupoContableId);

    List<ActivoFijo> findByEstado(String estado);
}