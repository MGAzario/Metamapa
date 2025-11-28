package ar.edu.utn.frba.dds.models.entity.consenso.impl;


import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import java.util.ArrayList;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Component("mayoriaSimpleStrategy")
public class CMayoriaSimpleStrategy implements IConsenso {

    private final IFuenteRepository fuenteRepository;

    public CMayoriaSimpleStrategy(IFuenteRepository fuenteRepository) {
        this.fuenteRepository = fuenteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hecho> aplicar(List<Hecho> hechosColeccion) {

        long totalFuentes = fuenteRepository.count();

        // Usamos Math.ceil para redondear hacia arriba (ej: de 5 fuentes, la mitad es 2.5 -> necesitamos 3)
        double minRequerido = Math.ceil(totalFuentes / 2.0);

        return hechosColeccion.stream()
                .filter(hecho -> hecho.getFuentes().size() >= minRequerido)
                .collect(Collectors.toList());
    }
}