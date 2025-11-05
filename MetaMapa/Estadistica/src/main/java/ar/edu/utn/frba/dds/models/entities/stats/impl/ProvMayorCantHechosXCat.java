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

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
@EqualsAndHashCode(callSuper = true)
@Data
@Component
@Entity
@DiscriminatorValue("ProvinciaMayorCantHechosXCat")
public class ProvMayorCantHechosXCat extends StatBase {

    @Override
    public void calculateStats(StatsInputDTO statsInputDTO, StatsFilterDTO statsFilterDTO) {
        String categoriaFiltro = statsFilterDTO.getCategoria();
        Set<Coleccion> colecciones = statsInputDTO.getColecciones();

        Map<String, Long> contadorProvincias = new HashMap<>();

        for (Coleccion coleccion : colecciones) {
            for (Hecho h : coleccion.getHechos()) {
                if (h.getCategoria().getNombre().equals(categoriaFiltro)) {
                    String provincia = h.getProvincia();
                    contadorProvincias.merge(provincia, 1L, Long::sum);
                }
            }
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
        this.setFiltro(categoriaFiltro);
        this.setFechaEstadistica(LocalDate.now());
    }

}
