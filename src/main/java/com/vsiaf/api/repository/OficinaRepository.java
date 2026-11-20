package com.vsiaf.api.repository;

import com.vsiaf.api.model.Oficina;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OficinaRepository extends JpaRepository<Oficina, Long> {
    Optional<Oficina> findByCodigoOficina(String codigoOficina);

    List<Oficina> findByUnidadId(Long unidadId);
}