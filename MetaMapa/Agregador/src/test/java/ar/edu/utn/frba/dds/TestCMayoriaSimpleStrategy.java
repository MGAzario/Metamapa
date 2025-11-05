package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.entity.consenso.impl.CMayoriaSimpleStrategy;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertTrue;

public class TestCMayoriaSimpleStrategy {
    @Test
    void hechoCumpleCriterio() {
        CMayoriaSimpleStrategy strategy = new CMayoriaSimpleStrategy();

        Hecho hecho1 = crearHecho("Titulo A", "Descripcion A", new Categoria("Noticias"));

        Set<Hecho> fuente1 = Set.of(hecho1); // un hecho
        Set<Hecho> fuente2 = Set.of(hecho1); // el mismo hecho, de otra fuente
        Set<Hecho> fuente3 = Set.of(new Hecho()); // otro hecho distinto

        List<Set<Hecho>> hechosPorFuente = List.of(fuente1, fuente2, fuente3); //agrupo las fuentes

        List<Hecho> consensuados = strategy.aplicar(hechosPorFuente); // aplico el algoritmo

        assertEquals(1, consensuados.size()); // chequeo que solo consensue uno
        assertTrue(consensuados.contains(hecho1)); // y que ese consensuado sea el hecho1
    }

    @Test
    void hechoNoCumpleCriterio() {
        CMayoriaSimpleStrategy strategy = new CMayoriaSimpleStrategy();

        Hecho hecho1 = crearHecho("Titulo A", "Descripcion A", new Categoria("Noticias"));

        Set<Hecho> fuente1 = Set.of(hecho1);
        Set<Hecho> fuente2 = Set.of(new Hecho()); // hecho distinto

        List<Set<Hecho>> hechosPorFuente = List.of(fuente1, fuente2);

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
