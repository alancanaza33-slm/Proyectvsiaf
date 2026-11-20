package com.vsiaf.api.repository;

import com.vsiaf.api.model.GrupoContable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface GrupoContableRepository extends JpaRepository<GrupoContable, Long> {
    Optional<GrupoContable> findByCodigoGrupo(String codigoGrupo);
}