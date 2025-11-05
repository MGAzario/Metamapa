package ar.edu.utn.frba.dds.models.repositories;

import ar.edu.utn.frba.dds.models.entities.stats.IStat;
import ar.edu.utn.frba.dds.models.entities.stats.StatBase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IStatsRepository extends JpaRepository<StatBase,Long> {
}
