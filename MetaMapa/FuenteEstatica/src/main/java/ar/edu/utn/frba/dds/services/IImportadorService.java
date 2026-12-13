package ar.edu.utn.frba.dds.services;


import ar.edu.utn.frba.dds.dtos.outputs.HechosOutputDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface IImportadorService {
    void importar(MultipartFile file) throws Exception;
    List<HechosOutputDTO> buscarTodos();
}
