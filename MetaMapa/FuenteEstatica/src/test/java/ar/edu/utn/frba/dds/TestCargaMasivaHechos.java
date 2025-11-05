//package ar.edu.utn.frba.dds;
//
//
//import ar.edu.utn.frba.dds.dtos.outputs.HechosOutputDTO;
//import ar.edu.utn.frba.dds.models.entities.importador.impl.AdapterCSV;
//import ar.edu.utn.frba.dds.models.entities.importador.IImportador;
//import ar.edu.utn.frba.dds.models.repositories.impl.HechosRepository;
//import ar.edu.utn.frba.dds.services.Impl.ImportadorService;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//
//import java.net.URL;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.util.Set;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//
//public class TestCargaMasivaHechos {
//
//    @Test
//    @DisplayName("Carga Masiva de Hechos")
//    public void testCargaMasivaHechos() throws Exception {
//
//        URL resourceUrl = getClass().getClassLoader().getResource("desastres_naturales_argentina.csv");
//        assertNotNull(resourceUrl);
//        Path path = Paths.get(resourceUrl.toURI());
//
//        IImportador importador = new AdapterCSV();
//        HechosRepository hechosRepository = new HechosRepository();
//        ImportadorService importadorService = new ImportadorService();
//
//        importadorService.importar(Files.newInputStream(path));
//        Set<HechosOutputDTO> hechos = importadorService.buscarTodos();
//        System.out.println("El tamanio del archivo es: " + hechos.size());
//
//        assertFalse(hechos.isEmpty());
//        assertEquals(15000, hechos.size());
//    }
//
//}