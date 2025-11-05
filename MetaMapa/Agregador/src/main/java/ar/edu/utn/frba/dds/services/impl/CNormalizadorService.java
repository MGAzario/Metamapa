package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.entity.Diccionario;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.repositories.IDiccionarioRepository;
import ar.edu.utn.frba.dds.services.INormalizadorService;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CNormalizadorService implements INormalizadorService {

  private IDiccionarioRepository diccionarioRepo;

  public CNormalizadorService(IDiccionarioRepository diccionarioRepo) {
    this.diccionarioRepo = diccionarioRepo;
  }

  @Override
  public String limpiarTexto(String input) {
    if (input == null) return null;
    String limpio = input.trim().replaceAll("\\s+", " ");
    limpio = Normalizer.normalize(limpio, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "");
    return limpio;
  }

  @Override
  public String normalizarConDiccionario(String tipo, String valor) {
    if (valor == null) return null;
    String base = limpiarTexto(valor).toLowerCase();
    return diccionarioRepo.findByTipoAndVarianteIgnoreCase(tipo, base)
        .map(Diccionario::getValorNormalizado)
        .orElse(valor);
  }

  @Override
  public Categoria normalizarCategoria(Categoria categoria) {
    if (categoria == null) return null;
    String normalizado = normalizarConDiccionario("categoria", categoria.getNombre());
    categoria.setNombre(normalizado);
    return categoria;
  }

  @Override
  public Hecho normalizarHecho(Hecho hecho) {
    hecho.setTitulo(limpiarTexto(hecho.getTitulo()));
    hecho.setLugar(normalizarConDiccionario("lugar", hecho.getLugar()));
    Categoria categoriasNormalizadas =  this.normalizarCategoria(hecho.getCategoria());
    hecho.setCategoria(categoriasNormalizadas);

    if (hecho.getFechaDelHecho() != null && hecho.getFechaDelHecho().isAfter(LocalDate.now())) {
      hecho.setCumpleCriterios(false);
    } else {
      hecho.setCumpleCriterios(true);
    }

    return hecho;
  }
}
