package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
import java.util.List;
import org.springframework.stereotype.Service;
@Service
public interface IHechosService {
    void actualizarFuentes();
    List<HechoOutputDTO> obtenerHechosDeUsuario(Long usuario);

    Long obtenerCantHechos();
}