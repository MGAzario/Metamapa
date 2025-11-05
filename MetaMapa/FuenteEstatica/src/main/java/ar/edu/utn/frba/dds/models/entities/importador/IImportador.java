package ar.edu.utn.frba.dds.models.entities.importador;

import ar.edu.utn.frba.dds.models.entities.Hecho;

import java.io.InputStream;
import java.util.List;


public interface IImportador {
    List<Hecho> importar(InputStream stream) throws Exception;
}
