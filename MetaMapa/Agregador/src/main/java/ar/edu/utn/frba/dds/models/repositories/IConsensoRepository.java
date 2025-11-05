package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entity.Consenso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IConsensoRepository extends JpaRepository<Consenso, Long> {}