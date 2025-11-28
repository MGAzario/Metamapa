package ar.edu.utn.frba.dds.models.entity.consenso.impl;


import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechosRepository;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Getter
@Component("multiplesMenciones")
public class CMultiplesMencionesStrategy implements IConsenso {

    private final IHechosRepository hechosRepository;

    public CMultiplesMencionesStrategy(IHechosRepository hechosRepository) {
        this.hechosRepository = hechosRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hecho> aplicar(List<Hecho> hechosColeccion) {
        List<Hecho> hechosCurados = new ArrayList<>();

        for (Hecho hecho : hechosColeccion) {

            if (hecho.getFuentes().size() < 2) {
                continue; // No cumple el mínimo, pasamos al siguiente
            }

            List<Hecho> hechosConMismoTitulo = hechosRepository.findByTitulo(hecho.getTitulo());

            boolean hayConflicto = false;

            for (Hecho otroHecho : hechosConMismoTitulo) {
                // Ignoramos si es el mismo objeto (por ID)
                if (otroHecho.getId().equals(hecho.getId())) {
                    continue;
                }

                if (!otroHecho.getFuentes().isEmpty()) {
                    if (!otroHecho.equals(hecho)) {
                        hayConflicto = true;
                        break;
                    }
                }
            }

            if (!hayConflicto) {
                hechosCurados.add(hecho);
            }
        }

        return hechosCurados;
    }
}