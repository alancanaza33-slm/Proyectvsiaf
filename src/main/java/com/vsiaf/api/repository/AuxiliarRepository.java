package com.vsiaf.api.repository;

import com.vsiaf.api.model.Auxiliar;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AuxiliarRepository extends JpaRepository<Auxiliar, Long> {
    Optional<Auxiliar> findByCodigoAuxiliar(String codigoAuxiliar);

    List<Auxiliar> findByGrupoContableId(Long grupoContableId);
}