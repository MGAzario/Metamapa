package ar.edu.utn.frba.dds.models.repositories;




import ar.edu.utn.frba.dds.models.entity.Fuente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface IFuenteRepository extends JpaRepository<Fuente, Long> {
    Optional<Fuente> findByNombre(String nombre);
}