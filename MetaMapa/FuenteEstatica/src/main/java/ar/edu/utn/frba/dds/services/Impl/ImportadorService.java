package ar.edu.utn.frba.dds.services.Impl;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.dtos.outputs.HechosOutputDTO;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.importador.IImportador;
import ar.edu.utn.frba.dds.models.repositories.IHechosEstaticaRepository;
import ar.edu.utn.frba.dds.services.IImportadorService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ImportadorService implements IImportadorService {

    @Autowired
    private IHechosEstaticaRepository hechosRepository;
    @Autowired
    private IImportador importador;

    private boolean hechosPendientes = false;

    @Override
    @Transactional
    public void importar(MultipartFile file) throws Exception {
        log.debug("Importando archivo CSV");

        List<Hecho> hechosImportados = importador.importar(file.getInputStream());
        if (hechosImportados.isEmpty()) {
            this.hechosPendientes = false;
            log.debug("No se importaron hechos.");
            return;
        }

        List<Hecho> hechosExistentes = hechosRepository.findAll();
        Map<String, Hecho> mapaExistentes = hechosExistentes.stream()
                .collect(Collectors.toMap(Hecho::getTitulo, h -> h));

        List<Hecho> hechosParaGuardar = new ArrayList<>();
        boolean huboCambios = false;

        for (Hecho nuevo : hechosImportados) {
            Hecho existente = mapaExistentes.get(nuevo.getTitulo());

            if (existente != null) {
                boolean cambio = false;

                if (!Objects.equals(existente.getDescripcion(), nuevo.getDescripcion())) {
                    existente.setDescripcion(nuevo.getDescripcion());
                    cambio = true;
                }
                if (!Objects.equals(existente.getCategoria(), nuevo.getCategoria())) {
                    existente.setCategoria(nuevo.getCategoria());
                    cambio = true;
                }
                if (!Objects.equals(existente.getFechaDelHecho(), nuevo.getFechaDelHecho())) {
                    existente.setFechaDelHecho(nuevo.getFechaDelHecho());
                    cambio = true;
                }
                if (!Objects.equals(existente.getLatitud(), nuevo.getLatitud()) ||
                        !Objects.equals(existente.getLongitud(), nuevo.getLongitud())) {
                    existente.setLatitud(nuevo.getLatitud());
                    existente.setLongitud(nuevo.getLongitud());
                    cambio = true;
                }

                if (cambio) {
                    hechosParaGuardar.add(existente);
                    huboCambios = true;
                }
            } else {
                // Nuevo hecho
                hechosParaGuardar.add(nuevo);
                huboCambios = true;
            }
        }

        if (!hechosParaGuardar.isEmpty()) {
            hechosRepository.saveAll(hechosParaGuardar);
        }

        this.hechosPendientes = huboCambios;
        log.debug("Importación terminada. Hechos actualizados o nuevos: " + hechosParaGuardar.size());
    }


    @Override
    public List<HechosOutputDTO> buscarTodos() {
        Optional<List<Hecho>> hechosNuevos = hechosRepository.findAllByModificado(true);
        log.debug("{}", hechosNuevos.get().size());
        List<HechosOutputDTO> hechosOutputDTOs = new ArrayList<>();
        if (hechosNuevos.isPresent()) {
            for (Hecho hecho : hechosNuevos.get()) {
                hecho.setModificado(false);
                hechosOutputDTOs.add(hechosOutputDTO(hecho));
            }
            return hechosOutputDTOs;
        }
        return List.of();
    }


    private HechosOutputDTO hechosOutputDTO(Hecho hecho){
        HechosOutputDTO hechosOutputDTO = new HechosOutputDTO();
        hechosOutputDTO.setTitulo(hecho.getTitulo());
        hechosOutputDTO.setDescripcion(hecho.getDescripcion());
        hechosOutputDTO.setCategoria(hecho.getCategoria().getNombre());
        hechosOutputDTO.setLatitud(hecho.getLatitud());
        hechosOutputDTO.setLongitud(hecho.getLongitud());
        hechosOutputDTO.setFechaDelHecho(hecho.getFechaDelHecho());
        hechosOutputDTO.setFechaCreacion(hecho.getFechaCreacion());
        return hechosOutputDTO;
    }
}
