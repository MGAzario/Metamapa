package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IHechoRepository extends JpaRepository<Hecho, Long> {
}
