package ar.edu.utn.frba.dds.models.entity.consenso.impl;


import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Getter
@Setter
@Component("mayoriaAbsolutaStrategy")
public class CMayoriaAbsolutaStrategy implements IConsenso {

    private final IFuenteRepository fuenteRepository;

    public CMayoriaAbsolutaStrategy(IFuenteRepository fuenteRepository) {
        this.fuenteRepository = fuenteRepository;
    }

    @Override
    @Transactional(readOnly = true) // Necesario para acceder a hecho.getFuentes()
    public List<Hecho> aplicar(List<Hecho> hechosColeccion) {

        // 1. Averiguamos cuántas fuentes totales existen en el sistema
        long totalFuentesSistema = fuenteRepository.count();

        // 2. Filtramos
        return hechosColeccion.stream()
                .filter(hecho -> hecho.getFuentes().size() == totalFuentesSistema)
                .collect(Collectors.toList());
    }
}