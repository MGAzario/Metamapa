package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.Diccionario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IDiccionarioRepository extends JpaRepository<Diccionario, Long> {
  Optional<Diccionario> findByTipoAndVarianteIgnoreCase(String tipo, String variante);
}
