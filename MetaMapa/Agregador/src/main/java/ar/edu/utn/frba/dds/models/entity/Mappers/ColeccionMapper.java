package ar.edu.utn.frba.dds.models.entity.Mappers;

import ar.edu.utn.frba.dds.dtos.response.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.models.entity.Coleccion;


import ar.edu.utn.frba.dds.models.entity.criterios.CriteriosFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ColeccionMapper {

    private final CriteriosFactory criteriosFactory;

    public static ColeccionOutputDTO toDTO(Coleccion coleccion) {
        ColeccionOutputDTO coleccionDTO = new ColeccionOutputDTO();
        coleccionDTO.setHandle(coleccion.getHandle());
        coleccionDTO.setTitulo(coleccion.getTitulo());
        coleccionDTO.setDescripcion(coleccion.getDescripcion());
        // TODO EXTRAER DE LA SESION EL USUARIO QUE CREO LA COLECCION
        //coleccionDTO.setCreadoPor(coleccion.getCreadoPor().getUsuario());
        if (coleccion.getAlgoritmoConsenso()!=null){
            coleccionDTO.setAlgoritmoConsenso(coleccion.getAlgoritmoConsenso().name());
        }
        return coleccionDTO;
    }
    /* public Coleccion fromDTO(ColeccionInputDTO dto) {
        Coleccion coleccion = new Coleccion();
        coleccion.setHandle(UUID.randomUUID().toString());
        coleccion.setTitulo(dto.getTitulo());
        coleccion.setDescripcion(dto.getDescripcion());

        // TODO EXTRAER DE LA SESION EL USUARIO QUE CREO LA COLECCION
        /*Usuario creador = usuariosRepository.findById(dto.getUsuarioID())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + dto.getUsuarioID()));
        coleccion.setCreadoPor(creador);
        */
    /*
        if (dto.getCriterios() != null) {
            Set<ColeccionCriterio> criterios = dto.getCriterios().stream()
                    .map(criteriosFactory::fromFiltro)
                    .peek(c -> c.setColeccion(coleccion))
                    .collect(Collectors.toSet());
            coleccion.setCriterios(criterios);
        }

        if (dto.getAlgoritmo() != null) {
            coleccion.setAlgoConsenso(AlgoConsenso.fromString(dto.getAlgoritmo())); 
        }

        return coleccion;
    }*/
}
