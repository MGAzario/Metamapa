package ar.edu.utn.frba.dds.models.entities.stats.impl;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.dtos.inputs.StatsFilterDTO;
import ar.edu.utn.frba.dds.dtos.inputs.StatsInputDTO;
import ar.edu.utn.frba.dds.dtos.outputs.StatsOutputDTO;
import ar.edu.utn.frba.dds.models.entities.coleccionesYHechos.Coleccion;
import ar.edu.utn.frba.dds.models.entities.coleccionesYHechos.Hecho;
import ar.edu.utn.frba.dds.models.entities.stats.IStat;
import ar.edu.utn.frba.dds.models.entities.stats.StatBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@EqualsAndHashCode(callSuper = true)
@Component
@Data
@Entity
@DiscriminatorValue("ProvinciaConMasHechos")
public class ProvinciaConMasHechos extends StatBase {

    @Override
    public void calculateStats(StatsInputDTO statsInputDTO, StatsFilterDTO statsFilterDTO) {
        String coleccionBuscada =  statsFilterDTO.getColeccion();
        Set<Coleccion> todasLasColecciones = statsInputDTO.getColecciones();
        Map<String, Long> contadorProvincias = new HashMap<>();
        Optional<Coleccion> coleccion = todasLasColecciones.stream()
                .filter(c -> c.getTitulo().equals(coleccionBuscada))
                .findFirst();

        if (coleccion.isPresent()) {
            for (Hecho hecho : coleccion.get().getHechos()) {
                String provincia = hecho.getProvincia();
                contadorProvincias.merge(provincia, 1L, Long::sum);
            }
            String provinciaMax = null;
            long max = 0;

            for (Map.Entry<String, Long> entry : contadorProvincias.entrySet()) {
                if (entry.getValue() > max) {
                    max = entry.getValue();
                    provinciaMax = entry.getKey();
                }
            }
            this.setValue(provinciaMax);
            this.setFiltro(coleccionBuscada);
            this.setFechaEstadistica(LocalDate.now());
        } else {
            log.debug("La colección seleccionada no existe en los datos del agregador");
        }

    }

}
