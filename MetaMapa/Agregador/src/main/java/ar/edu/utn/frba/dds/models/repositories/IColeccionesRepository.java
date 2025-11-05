package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entity.Coleccion;
import ar.edu.utn.frba.dds.models.entity.Fuente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IColeccionesRepository extends JpaRepository<Coleccion, Long> {
    Coleccion findByHandle(String handle);
    boolean existsByHandle(String handle);
    List<Coleccion> findByFuentes(Fuente fuente);
    @Modifying
    int deleteByHandle(String handle);
}
