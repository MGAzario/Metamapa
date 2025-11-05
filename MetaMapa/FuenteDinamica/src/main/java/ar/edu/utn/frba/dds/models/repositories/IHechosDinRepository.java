package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.EstadoRevisionHecho;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface IHechosDinRepository extends JpaRepository<Hecho, Long> {
  List<Hecho> findByUsuarioId(Long id);
  List<Hecho> findByEstadoRevision(EstadoRevisionHecho estado);
  @Query("SELECT COUNT(DISTINCT h.usuarioId) FROM Hecho h")
  Long contarUsuariosDistintos();
}
