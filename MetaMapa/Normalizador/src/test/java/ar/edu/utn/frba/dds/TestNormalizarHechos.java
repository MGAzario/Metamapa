package ar.edu.utn.frba.dds;
import ar.edu.utn.frba.dds.models.entities.Categoria;
import ar.edu.utn.frba.dds.models.entities.Diccionario;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.repositories.IDiccionarioRepository;
import ar.edu.utn.frba.dds.services.impl.CNormalizadorService;
import java.util.Arrays;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;


public class TestNormalizarHechos {

  @Mock
  private IDiccionarioRepository diccionarioRepo;

  @InjectMocks
  private CNormalizadorService normalizadorService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void testNormalizarHecho() {

    Hecho hecho = new Hecho();
    hecho.setTitulo("   Título con   espacios   ");
    //hecho.setUbicacion(new Ubicacion(null, "caba", null));

    Categoria cat1 = new Categoria();
    cat1.setNombre("tecnología");
    hecho.setCategorias(Arrays.asList(cat1));

    // Mock del repositorio para normalizar ubicaciones
    when(diccionarioRepo.findByTipoAndVarianteIgnoreCase("ubicacion", "caba"))
        .thenReturn(Optional.of(new Diccionario("ubicacion", "caba", "Ciudad Autónoma de Buenos Aires")));

    when(diccionarioRepo.findByTipoAndVarianteIgnoreCase("categoria", "tecnología"))
        .thenReturn(Optional.of(new Diccionario("categoria", "tecnología", "Tecnología")));

    Hecho normalizado = normalizadorService.normalizarHecho(hecho);

    assertEquals("Título con espacios", normalizado.getTitulo()); // limpieza de texto
    assertEquals("Ciudad Autónoma de Buenos Aires", normalizado.getUbicacion().getLugar()); // normalización con diccionario
    assertEquals("Tecnología", normalizado.getCategorias().get(0).getNombre()); // categoría normalizada
    //assertNotNull(normalizado.getFechaCreacion()); // asignada si era null
    //assertNotNull(normalizado.getFechaDelHecho()); // asignada si era null
    //assertTrue(normalizado.getFechaCreacion() instanceof LocalDate);
  }
}
