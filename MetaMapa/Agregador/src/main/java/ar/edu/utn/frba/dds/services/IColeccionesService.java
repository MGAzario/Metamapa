package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.dtos.PaginacionRequest;
import ar.edu.utn.frba.dds.dtos.request.ColeccionForm;
import ar.edu.utn.frba.dds.dtos.request.FiltroHechosDTO;
import ar.edu.utn.frba.dds.dtos.request.Hechos.HechoDTO;
import ar.edu.utn.frba.dds.dtos.response.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
import ar.edu.utn.frba.dds.dtos.response.HechosPageResponse;
import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.Hecho;
import ar.edu.utn.frba.dds.models.entity.ModoNavegacion;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Set;

public interface IColeccionesService {
    ColeccionOutputDTO crearColeccion(ColeccionForm dto);
    Set<ColeccionOutputDTO> obtenerTodas();
    //ColeccionOutputDTO actualizarColeccion(String handle, ColeccionForm criterioSeleccionado);
    void eliminarColeccion(String handle);
    void recalcularColeccion(List<Hecho> hechos, Fuente fuente);
    List<ColeccionOutputDTO> obtenerPagina(Pageable pageable);
    //Set<HechoOutputDTO> obtenerHechos(String handle);
    List<ColeccionOutputDTO> obtenerColeccionRandom(int cantidad);
    HechosPageResponse obtenerHechos(PaginacionRequest paginacionRequest);
    List<HechoDTO> obtenerHechosRandom(int cantidad);
    ColeccionForm actualizarColeccion(ColeccionForm coleccionForm);
    ColeccionOutputDTO cambiarAlgoritmo(String handle, String algoritmo);

    void agregarFuente(String handle, Fuente fuente);

    void quitarFuente(String handle, Long fuenteId);

    Long obtenerCantColecciones();

    // Set<HechoOutputDTO> obtenerHechosFiltrados(String handle, ModoNavegacion modo, Set<FiltroHechosDTO> filtros);
}
