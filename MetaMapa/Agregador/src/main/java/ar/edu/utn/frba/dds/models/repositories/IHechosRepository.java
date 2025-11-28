package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface IHechosRepository extends JpaRepository<Hecho, Long> {
  List<Hecho> findAllByFuentes(Fuente fuente, Sort sort);
  List<Hecho> findHechosByUsuarioId(Long userid, Sort sort);
  List<Hecho> findByTitulo(String titulo);
  Page<Hecho> findDistinctByFuentes_NombreIn(List<String> nombresFuentes, Pageable pageable);
  List<Hecho> findByTituloIn(Collection<String> titulos);
  List<Hecho> findDistinctByFuentesIn(List<Fuente> fuentes);

  @Query("SELECT DISTINCT h FROM Hecho h LEFT JOIN FETCH h.fuentes WHERE h.titulo IN :titulos")
  List<Hecho> findByTituloInWithFuentes(@Param("titulos") Collection<String> titulos);


  @Query(value = "SELECT * FROM hecho ORDER BY RAND() LIMIT :cantidad", nativeQuery = true)
  List<Hecho> findRandomHechos(@Param("cantidad") int cantidad);

  @Query("""
  SELECT DISTINCT h FROM Hecho h
  LEFT JOIN h.categoria cat
  LEFT JOIN h.fuentes f
  LEFT JOIN h.coleccion col
  LEFT JOIN h.coleccionConsensuada colc
  WHERE h.dadoDeBaja = false
    AND (
         (:curado = true  AND colc.handle = :handle)
      OR (:curado = false AND col.handle  = :handle)
    )
    AND (:desde IS NULL OR h.fechaDelHecho >= :desde)
    AND (:hasta IS NULL OR h.fechaDelHecho <= :hasta)
    AND (:catId IS NULL OR cat.id = :catId)
    AND (:catNombre IS NULL OR :catNombre = '' OR LOWER(cat.nombre) = LOWER(:catNombre))
    AND (:fuenteId IS NULL OR f.id = :fuenteId)
    AND (:fuenteNombre IS NULL OR LOWER(f.nombre) LIKE LOWER(CONCAT('%', :fuenteNombre, '%')))
    AND (:ubicTxt IS NULL OR LOWER(h.lugar) LIKE LOWER(CONCAT('%', :ubicTxt, '%')))
    AND (
      :lat IS NULL OR :lon IS NULL OR :radioKm IS NULL OR
      h.coordenada.latitud  BETWEEN (:lat - :radioKm/111.0) AND (:lat + :radioKm/111.0)
    )
    AND (
      :lat IS NULL OR :lon IS NULL OR :radioKm IS NULL OR
      h.coordenada.longitud BETWEEN (:lon - :radioKm/111.0) AND (:lon + :radioKm/111.0)
    )
  """)
  Page<Hecho> buscarFiltrado(
          @Param("handle") String handle,
          @Param("curado") boolean curado,
          @Param("desde") LocalDate desde,
          @Param("hasta") LocalDate hasta,
          @Param("catId") Long catId,
          @Param("catNombre") String catNombre,
          @Param("fuenteId") Long fuenteId,
          @Param("fuenteNombre") String fuenteNombre,
          @Param("ubicTxt") String ubicTxt,
          @Param("lat") Double lat,
          @Param("lon") Double lon,
          @Param("radioKm") Double radioKm,
          Pageable pageable
  );
}