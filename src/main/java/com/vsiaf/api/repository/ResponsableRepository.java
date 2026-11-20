package com.vsiaf.api.repository;

import com.vsiaf.api.model.Responsable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ResponsableRepository extends JpaRepository<Responsable, Long> {
    Optional<Responsable> findByCi(String ci);

    List<Responsable> findByOficinaId(Long oficinaId);
}