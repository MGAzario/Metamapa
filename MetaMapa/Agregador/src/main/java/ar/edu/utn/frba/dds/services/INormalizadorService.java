package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.entity.Hecho;

public interface INormalizadorService {
  public String limpiarTexto(String input);
  public String normalizarConDiccionario(String tipo, String valor);
  public Categoria normalizarCategoria(Categoria categoria);
  public Hecho normalizarHecho(Hecho hecho);
}
