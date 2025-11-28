package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.dtos.response.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.dtos.response.FuenteDTO;
import ar.edu.utn.frba.dds.dtos.response.HechoOutputDTO;
import ar.edu.utn.frba.dds.models.entity.Coleccion;
import ar.edu.utn.frba.dds.models.entity.Fuente;
import ar.edu.utn.frba.dds.models.entity.criterios.TipoCriterio;
import ar.edu.utn.frba.dds.models.entity.Categoria;
import ar.edu.utn.frba.dds.models.repositories.ICategoriaRepository;
import ar.edu.utn.frba.dds.models.repositories.IColeccionesRepository;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.services.IColeccionesService;
import ar.edu.utn.frba.dds.services.impl.HechosService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/atributos")
public class FrontController {

    private ICategoriaRepository categoriaRepository;
    private IFuenteRepository fuenteRepository;
    private IColeccionesRepository coleccionesRepository;
    private HechosService hechosService;

  public FrontController(ICategoriaRepository categoriaRepository,
                           IFuenteRepository fuenteRepository,
                           IColeccionesRepository coleccionesRepository) {
        this.categoriaRepository = categoriaRepository;
        this.fuenteRepository = fuenteRepository;
        this.coleccionesRepository = coleccionesRepository;
    }

    @GetMapping("/criterios")
    public List<String> obtenerCriterios(){
        TipoCriterio[] criterios = TipoCriterio.values();
        List<String> lista = new ArrayList<>();
        for (TipoCriterio criterio : criterios) {
            String textoFormateado = Arrays.stream(criterio.name().toLowerCase().split("_"))
                    .map(s -> s.substring(0, 1).toUpperCase() + s.substring(1))
                    .collect(Collectors.joining(" "));
            lista.add(textoFormateado);
        }
        return lista;
    }

    @GetMapping("/categorias")
    public List<String> obtenerCategorias(){
        List<Categoria> categorias = categoriaRepository.findAll();
        return categorias.stream().map(Categoria::getNombre).collect(Collectors.toList());
    }
    // TODO: VER COMO DEVOLVER LAS UBICACIONES
    @GetMapping("/ubicaciones")
    public List<String> obtenerUbicaciones(){
        List<Categoria> ubicaciones = categoriaRepository.findAll();
        return ubicaciones.stream().map(Categoria::getNombre).collect(Collectors.toList());
    }
    @GetMapping("/fuentes")
    public List<FuenteDTO> obtenerFuentes(){
        List<Fuente> fuentes = fuenteRepository.findAll();
        List<FuenteDTO> fuenteDTOs = new ArrayList<>();
        for (Fuente fuente : fuentes) {
            FuenteDTO fuenteDTO = new FuenteDTO();
            fuenteDTO.setId(fuente.getId());
            fuenteDTO.setNombre(fuente.getNombre());
            fuenteDTOs.add(fuenteDTO);
        }
        return fuenteDTOs;
    }

    @GetMapping("/colecciones")
    public List<ColeccionOutputDTO> obtenerColecciones(){
        List<Coleccion> colecciones = coleccionesRepository.findAll();
        List<ColeccionOutputDTO> coleccionDTOs = new ArrayList<>();
        for (Coleccion coleccion : colecciones) {
            ColeccionOutputDTO coleccionDTO = new ColeccionOutputDTO();
            coleccionDTO.setTitulo(coleccion.getTitulo());
            coleccionDTO.setDescripcion(coleccion.getDescripcion());
            coleccionDTO.setHandle(coleccion.getHandle());
            coleccionDTO.setAlgoritmoConsenso(coleccion.getAlgoritmoConsenso().name());
            coleccionDTOs.add(coleccionDTO);
        }
        return coleccionDTOs;
    }

}

