package ar.edu.utn.frba.dds.models.entities.stats.impl;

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
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Component
@Data
@Entity
@DiscriminatorValue("CategoriaMayorCantHechos")
public class CategoriaMayorCantHechos extends StatBase {


    @Override
    public void calculateStats(StatsInputDTO statsInputDTO, StatsFilterDTO statsFilterDTO) {
        Set<Coleccion> colecciones = statsInputDTO.getColecciones();

        Map<String, Long> contadorCategorias = new HashMap<>();

        for (Coleccion coleccion : colecciones) {
            for (Hecho hecho : coleccion.getHechos()) {
                String nombreCategoria = hecho.getCategoria().getNombre();
                contadorCategorias.merge(nombreCategoria, 1L, Long::sum);
            }
        }

        String categoriaMax = null;
        long max = 0;

        for (Map.Entry<String, Long> entry : contadorCategorias.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                categoriaMax = entry.getKey();
            }
        }

        this.setValue(categoriaMax);
        this.setFechaEstadistica(LocalDate.now());
    }



}
