package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.models.entities.Categoria;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.Ubicacion;

public interface INormalizadorService {
  public String limpiarTexto(String input);
  public String normalizarConDiccionario(String tipo, String valor);
  public Ubicacion normalizarUbicacion(Ubicacion ubicacion);
  public Categoria normalizarCategoria(Categoria categoria);
  public Hecho normalizarHecho(Hecho hecho);
}
