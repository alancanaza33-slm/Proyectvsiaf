package com.vsiaf.api.repository;

import com.vsiaf.api.model.Responsable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ResponsableRepository extends JpaRepository<Responsable, Long> {

    Optional<Responsable> findByCi(String ci);

    boolean existsByCi(String ci);

    boolean existsByCiAndIdNot(String ci, Long id);

    List<Responsable> findByOficinaId(Long oficinaId);

    List<Responsable> findByOficinaIdOrderByIdAsc(Long oficinaId);

    boolean existsByOficinaId(Long oficinaId);

    boolean existsByOficinaIdAndEstado(Long oficinaId, String estado);
}