package ar.edu.utn.frba.dds.models.entity.detectorDeSpam.impl;

import ar.edu.utn.frba.dds.models.entity.detectorDeSpam.IDetectorDeSpamStrategy;
import java.util.Arrays;
import java.util.List;

public class CDetectorSpamBasicoStrategy implements IDetectorDeSpamStrategy {

  private static final List<String> PALABRAS_SPAM = Arrays.asList(
      "gratis", "oferta", "dinero", "ganá", "promoción", "compra ya",
      "haz clic", "bitcoin", "sex", "viagra", "trabajo desde casa"
  );

  public boolean esSpam(String contenido) {
    if (contenido == null || contenido.isEmpty()) return false;

    String texto = contenido.toLowerCase();

    //contiene palabras típicas de spam
    for (String palabra : PALABRAS_SPAM) {
      if (texto.contains(palabra)) {
        return true;
      }
    }

    //exceso de signos de exclamación
    long signos = texto.chars().filter(c -> c == '!').count();
    if (signos > 5) return true;

    //mayúsculas excesivas
    long mayus = contenido.chars().filter(Character::isUpperCase).count();
    return (double) mayus / contenido.length() > 0.7;
  }
}
