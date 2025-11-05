package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.entity.Coleccion;

import ar.edu.utn.frba.dds.models.entity.Consenso;
import ar.edu.utn.frba.dds.models.entity.EstadoHechoColeccion;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.repositories.IColeccionesRepository;
import ar.edu.utn.frba.dds.models.repositories.IConsensoRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechosRepository;
import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import ar.edu.utn.frba.dds.models.entity.consenso.impl.AlgoritmosFactory;
import ar.edu.utn.frba.dds.models.entity.consenso.impl.ConsensoApplier;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
@RequiredArgsConstructor
public class ConsensoBatchService {

  private final IColeccionesRepository coleccionRepository;
  private final IHechosRepository hechosRepository;
  private final ConsensoApplier consensoApplier;

  private final IConsensoRepository consensoRepo;
/*
  @Scheduled(cron = "0 0 * * * *")
  public void recalcularConsenso() {
    var colecciones = coleccionRepository.findAll();

    for (Coleccion col : colecciones) {
      try {
        recalcularConsensoDeColeccion(col); // acá va @Transactional
      } catch (Exception e) {
        log.error("Error en consenso para coleccion {}", col.getHandle(), e);
      }
    }
  }

  public void recalcularConsensoDeColeccion(Coleccion col){
    var sort = Sort.by(Sort.Direction.DESC, "fechaDelHecho");
    Map<Fuente, List<Hecho>> porFuente = new LinkedHashMap<>();
    for (Fuente f : col.getFuentes()) {
      if (f instanceof FuenteMetamapa) continue;

      var hechosOrdenados = hechosRepository.findAllByFuente(f, sort)
          .stream()
          .filter(Hecho::estaActivo)
          .toList();

      if (!hechosOrdenados.isEmpty()) {
        porFuente.put(f, hechosOrdenados);
      }
    }

    // aplico consenso
    IConsenso algoritmo = AlgoritmosFactory.crear(col.getAlgoConsenso());
    var consensuados = consensoApplier.apply(algoritmo, porFuente);

    var idsConsenso = consensuados.stream()
        .map(Hecho::getId)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());

    var todosDeColeccion = hechosRepository.findAllByFuenteIn(col.getFuentes(), sort)
        .stream()
        .filter(Hecho::estaActivo)
        .toList();

    for (Hecho h : todosDeColeccion) {
      h.setCurado(idsConsenso.contains(h.getId()));
    }
    hechosRepository.saveAll(todosDeColeccion);

    Map<String, Hecho> unificaExterna = consensuados.stream()
        .filter(h -> h.getExternaId() != null)
        .collect(Collectors.toMap(
            Hecho::getExternaId,
            h -> h,
            (a, b) -> a   // si hay duplicado, se queda con el primero
        ));
    for (var entry : unificaExterna.entrySet()) {
      String externaId = entry.getKey();
      Hecho elegido = entry.getValue();

      ColeccionHecho ch = chRepo.findByColeccionAndExternaId(col, externaId)
          .orElseGet(() -> {
            ColeccionHecho nuevo = new ColeccionHecho();
            nuevo.setColeccion(col);
            nuevo.setExternaId(externaId);
            return nuevo;
          });

      ch.setHechoElegido(elegido);
      ch.setEstado(EstadoHechoColeccion.CONSENSUADO);
      ch.setAlgoritmo(col.getAlgoConsenso());
      chRepo.save(ch);

      Consenso hist = new Consenso();
      hist.setColeccion(col);
      hist.setExternaId(externaId);
      hist.setHechoElegido(elegido);
      hist.setAlgoritmo(col.getAlgoConsenso());
      consensoRepo.save(hist);
    }
  }
  */

}