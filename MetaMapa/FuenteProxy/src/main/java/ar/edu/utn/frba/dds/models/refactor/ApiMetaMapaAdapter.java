package ar.edu.utn.frba.dds.models.refactor;

import ar.edu.utn.frba.dds.models.dtos.outputs.HechoOutputDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ApiMetaMapaAdapter implements IProveedorExterno {

    @Value("${api.metamapa.url}")
    private String url;

    @Override
    public List<HechoOutputDto> obtenerDatos() {
        return List.of();
    }

    @Override
    public String getNombreProveedor() {
        return "Metamapa";
    }
}
