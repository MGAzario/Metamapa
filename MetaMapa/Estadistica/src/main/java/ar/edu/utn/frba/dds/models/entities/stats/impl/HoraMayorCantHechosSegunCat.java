package ar.edu.utn.frba.dds.models.entities.stats.impl;


import ar.edu.utn.frba.dds.dtos.inputs.StatsFilterDTO;
import ar.edu.utn.frba.dds.dtos.inputs.StatsInputDTO;
import ar.edu.utn.frba.dds.models.entities.coleccionesYHechos.Coleccion;
import ar.edu.utn.frba.dds.models.entities.coleccionesYHechos.Hecho;
import ar.edu.utn.frba.dds.models.entities.stats.IStat;
import ar.edu.utn.frba.dds.models.entities.stats.StatBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Component
@Data
@Entity
@DiscriminatorValue("HoraMayorCantHechosSegunCat")
public class HoraMayorCantHechosSegunCat extends StatBase {

    @Override
    public void calculateStats(StatsInputDTO statsInputDTO, StatsFilterDTO statsFilterDTO) {
        String categoriaFiltro = statsFilterDTO.getCategoria2();
        Set<Coleccion> colecciones = statsInputDTO.getColecciones();


        Map<Integer, Long> contadorHoras = new HashMap<>();

        for (Coleccion coleccion : colecciones) {
            for (Hecho h : coleccion.getHechos()) {
                if (h.getCategoria().getNombre().equals(categoriaFiltro)) {
                    int hora = h.getFechaDelHecho().getHour(); // devuelve 0 a 23
                    contadorHoras.merge(hora, 1L, Long::sum);
                }
            }
        }


        int horaMax = -1;
        long max = 0;
        for (Map.Entry<Integer, Long> entry : contadorHoras.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                horaMax = entry.getKey();
            }
        }

        this.setFiltro(categoriaFiltro);
        this.setFechaEstadistica(LocalDate.now());
        this.setValue(String.valueOf(horaMax));

    }

}
