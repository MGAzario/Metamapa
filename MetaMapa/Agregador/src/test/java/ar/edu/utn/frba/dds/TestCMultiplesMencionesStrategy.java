package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.entity.consenso.impl.CMultiplesMencionesStrategy;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TestCMultiplesMencionesStrategy {
  @Test
  void hechoDesdeMultiplesFuentes() {
    CMultiplesMencionesStrategy strategy = new CMultiplesMencionesStrategy();

    Hecho hecho1 = crearHecho("Titulo A", "Descripcion A", new Categoria("Noticias"));

    Set<Hecho> fuente1 = new HashSet<>();
    fuente1.add(hecho1);

    Set<Hecho> fuente2 = new HashSet<>();
    fuente2.add(hecho1); // mismo hecho repetido en otra fuente

    List<Set<Hecho>> hechosPorFuente = List.of(fuente1, fuente2);

    List<Hecho> consensuados = strategy.aplicar(hechosPorFuente);

    assertEquals(1, consensuados.size());
    assertTrue(consensuados.contains(hecho1));
  }

  @Test
  void hechoUnico() {
    CMultiplesMencionesStrategy strategy = new CMultiplesMencionesStrategy();

    Hecho hecho1 = crearHecho("Titulo A", "Descripcion A", new Categoria("Noticias"));

    Set<Hecho> fuente1 = new HashSet<>();
    fuente1.add(hecho1);

    List<Set<Hecho>> hechosPorFuente = List.of(fuente1);

    List<Hecho> consensuados = strategy.aplicar(hechosPorFuente);

    assertTrue(consensuados.isEmpty());
  }

  private Hecho crearHecho(String titulo, String descripcion, Categoria categoria) {
    Hecho hecho = new Hecho();
    hecho.setTitulo(titulo);
    hecho.setDescripcion(descripcion);
    hecho.setCategoria(categoria);
    hecho.setLatitud(10.0);
    hecho.setLongitud(20.0);
    hecho.setFechaDelHecho(LocalDate.now());
    hecho.setFechaCreacion(LocalDate.now());
    return hecho;
  }
}
