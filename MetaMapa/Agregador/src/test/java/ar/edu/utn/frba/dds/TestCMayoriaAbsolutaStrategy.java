package ar.edu.utn.frba.dds;

import ar.edu.utn.frba.dds.models.entity.consenso.impl.CMayoriaAbsolutaStrategy;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertTrue;

public class TestCMayoriaAbsolutaStrategy {

    @Test
    void hechoCumpleCriterio() {
        CMayoriaAbsolutaStrategy strategy = new CMayoriaAbsolutaStrategy();

        Hecho hecho1 = crearHecho("Titulo A", "Descripcion A", new Categoria("Noticias"));

        Set<Hecho> fuente1 = Set.of(hecho1);
        Set<Hecho> fuente2 = Set.of(hecho1);
        Set<Hecho> fuente3 = Set.of(hecho1);

        List<Set<Hecho>> hechosPorFuente = List.of(fuente1, fuente2, fuente3);

        List<Hecho> consensuados = strategy.aplicar(hechosPorFuente);

        assertEquals(1, consensuados.size());
        assertTrue(consensuados.contains(hecho1));}

    @Test
    void hechoNoCumpleCriterio(){
        CMayoriaAbsolutaStrategy strategy = new CMayoriaAbsolutaStrategy();

        Hecho hecho1 = crearHecho("Titulo A", "Descripcion A",new Categoria("Noticias"));
        Hecho hecho2 = crearHecho("Titulo B", "Descripcion B", new Categoria("Noticias"));

        Set<Hecho> fuente1 = Set.of(hecho1);
        Set<Hecho> fuente2 = Set.of(hecho1);
        Set<Hecho> fuente3 = Set.of(hecho2); // distinto hecho

        List<Set<Hecho>> hechosPorFuente = List.of(fuente1, fuente2, fuente3);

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
