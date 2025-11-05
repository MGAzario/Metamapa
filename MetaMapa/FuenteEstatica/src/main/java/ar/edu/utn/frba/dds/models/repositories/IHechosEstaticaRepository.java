package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IHechosEstaticaRepository extends JpaRepository<Hecho, Long> {
    Optional<Hecho> findByTitulo(String titulo);
    Optional<List<Hecho>> findAllByModificado(Boolean modificado);
}
