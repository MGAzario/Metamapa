package ar.edu.utn.frba.dds.models.entity.criterios;

import ar.edu.utn.frba.dds.dtos.request.CriterioSeleccionado;
import ar.edu.utn.frba.dds.dtos.request.FiltroHechosDTO;

import ar.edu.utn.frba.dds.models.entity.criterios.ColeccionCriterio;
import ar.edu.utn.frba.dds.models.entity.criterios.OperadorLogico;
import ar.edu.utn.frba.dds.models.entity.criterios.impl.CriterioEsCategoria;
import ar.edu.utn.frba.dds.models.entity.criterios.impl.CriterioFechaEntre;
import ar.edu.utn.frba.dds.models.entity.criterios.impl.CriterioUbicacion;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.repositories.ICategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CriteriosFactory {

    @Autowired
    ICategoriaRepository categoriaRepository;

    public ColeccionCriterio crearCriterio (CriterioSeleccionado criterioSeleccionado) {
        ColeccionCriterio coleccionCriterio;

        switch (criterioSeleccionado.getTipo()) {
            case "Fecha del Hecho" -> {
                CriterioFechaEntre cf = new CriterioFechaEntre();
                cf.setDesde(LocalDate.parse(criterioSeleccionado.getFechaDesde()));
                cf.setHasta(LocalDate.parse(criterioSeleccionado.getFechaHasta()));
                coleccionCriterio = cf;
            }
            case "Categoría" -> {
                CriterioEsCategoria cc = new CriterioEsCategoria();
                Categoria categoria = categoriaRepository.findByNombre(criterioSeleccionado.getCategoria()).isPresent() ? categoriaRepository.findByNombre(criterioSeleccionado.getCategoria()).get() : null;
                cc.setCategoria(categoria);
                coleccionCriterio = cc;
            }
            /*
            case POR_UBICACION -> {
                CriterioUbicacion cu = new CriterioUbicacion();
                cu.setLatMin(f.getLatMin());
                cu.setLatMax(f.getLatMax());
                cu.setLonMax(f.getLonMax());
                cu.setLonMin(f.getLonMin());
                coleccionCriterio = cu;
            }*/
            default -> throw new IllegalArgumentException("Tipo no soportado: " + criterioSeleccionado.getTipo());
        }
        coleccionCriterio.setOperador(OperadorLogico.AND);
        return coleccionCriterio;
    }

    public ColeccionCriterio fromFiltro(FiltroHechosDTO f) {
        ColeccionCriterio c;
        switch (f.getTipo()) {
            case POR_FECHA_DEL_HECHO -> {
                CriterioFechaEntre cf = new CriterioFechaEntre();
                cf.setDesde(f.getDesde());
                cf.setHasta(f.getHasta());
                c = cf;
            }
            case POR_CATEGORIA -> {
                CriterioEsCategoria cc = new CriterioEsCategoria();
                Categoria categoria = new Categoria(f.getCategoriaNombre());
                cc.setCategoria(categoria);
                c = cc;
            }
            case POR_UBICACION -> {
                CriterioUbicacion cu = new CriterioUbicacion();
                cu.setLatMin(f.getLatMin());
                cu.setLatMax(f.getLatMax());
                cu.setLonMax(f.getLonMax());
                cu.setLonMin(f.getLonMin());
                c = cu;
            }
            default -> throw new IllegalArgumentException("Tipo no soportado: " + f.getTipo());
        }

        c.setOperador(f.getOperador() != null ? f.getOperador() : OperadorLogico.AND);
        return c;
    }
}