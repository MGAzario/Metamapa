package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.models.entities.Categoria;
import ar.edu.utn.frba.dds.models.entities.Diccionario;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.Ubicacion;
import ar.edu.utn.frba.dds.models.repositories.IDiccionarioRepository;
import ar.edu.utn.frba.dds.services.INormalizadorService;
import java.text.Normalizer;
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
  public Ubicacion normalizarUbicacion(Ubicacion ubicacion) {
    if (ubicacion == null) return null;
    String normalizado = normalizarConDiccionario("ubicacion", ubicacion.getLugar());
    ubicacion.setLugar(normalizado);
    return ubicacion;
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
    hecho.setUbicacion(normalizarUbicacion(hecho.getUbicacion()));
    hecho.setCategorias(
        hecho.getCategorias().stream()
            .map(this::normalizarCategoria)
            .distinct()
            .collect(Collectors.toList())
    );
    return hecho;
  }
}
