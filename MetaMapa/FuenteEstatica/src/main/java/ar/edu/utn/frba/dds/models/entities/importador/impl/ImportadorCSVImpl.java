package ar.edu.utn.frba.dds.models.entities.importador.impl;

import ar.edu.utn.frba.dds.dtos.outputs.HechoCSVDTO;
import ar.edu.utn.frba.dds.models.entities.Categoria;
import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.importador.IImportador;
import ar.edu.utn.frba.dds.models.repositories.ICategoriasRepository;
import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Component
public class ImportadorCSVImpl implements IImportador {

    private final ICategoriasRepository categoriaRepository;

    public ImportadorCSVImpl(ICategoriasRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public List<Hecho> importar(InputStream stream) throws Exception {
        CSVParser parser = new CSVParserBuilder().withSeparator(',').build();

        try (InputStreamReader reader = new InputStreamReader(stream);
             CSVReader csvReader = new CSVReaderBuilder(reader).withCSVParser(parser).build()) {

            CsvToBean<HechoCSVDTO> csvToBean = new CsvToBeanBuilder<HechoCSVDTO>(csvReader)
                    .withType(HechoCSVDTO.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            List<HechoCSVDTO> listaDTO = csvToBean.parse();
            List<Hecho> hechosFinales = new ArrayList<>();

            List<Categoria> categoriasExistentes = categoriaRepository.findAll();
            Map<String, Categoria> mapaCategorias = categoriasExistentes.stream()
                    .collect(Collectors.toMap(Categoria::getNombre, c -> c));

            List<Categoria> nuevasCategorias = new ArrayList<>();

            for (HechoCSVDTO dto : listaDTO) {
                String nombreCat = dto.getCategoria();
                if (nombreCat == null || nombreCat.isBlank()) {
                    throw new IllegalArgumentException("El nombre de la categoría no puede ser null o vacío");
                }

                Categoria categoria = mapaCategorias.get(nombreCat);
                if (categoria == null) {
                    categoria = new Categoria();
                    categoria.setNombre(nombreCat);
                    nuevasCategorias.add(categoria);
                    mapaCategorias.put(nombreCat, categoria);
                }

                Hecho hecho = new Hecho();
                hecho.setTitulo(dto.getTitulo());
                hecho.setDescripcion(dto.getDescripcion());
                hecho.setCategoria(categoria);
                hecho.setFechaDelHecho(dto.getFechaDelHecho());
                hecho.setLatitud(dto.getLatitud());
                hecho.setLongitud(dto.getLongitud());
                hecho.setFechaCreacion(LocalDate.now());

                if (hechosFinales.stream().noneMatch(h -> h.getTitulo().equals(hecho.getTitulo()))) {
                    hechosFinales.add(hecho);
                }
            }

            if (!nuevasCategorias.isEmpty()) {
                categoriaRepository.saveAll(nuevasCategorias);
            }

            return hechosFinales;
        }
    }
}
