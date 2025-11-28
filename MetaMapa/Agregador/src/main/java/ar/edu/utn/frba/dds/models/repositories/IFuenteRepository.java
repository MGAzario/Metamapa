package ar.edu.utn.frba.dds.models.repositories;




import ar.edu.utn.frba.dds.models.entity.Fuente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface IFuenteRepository extends JpaRepository<Fuente, Long> {
    @Query("SELECT f.nombre FROM Fuente f")
    List<String> findAllNombres();
    List<Fuente> findByNombreIn(Collection<String> nombres);
    Optional<Fuente> findByNombre(String nombre);
}