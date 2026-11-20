package com.vsiaf.api.repository;

import com.vsiaf.api.model.Unidad;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UnidadRepository extends JpaRepository<Unidad, Long> {
    Optional<Unidad> findByCodigoEntidad(String codigoEntidad);
}