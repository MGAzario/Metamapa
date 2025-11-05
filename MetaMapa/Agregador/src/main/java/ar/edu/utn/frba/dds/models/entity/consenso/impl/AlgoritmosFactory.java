package ar.edu.utn.frba.dds.models.entity.consenso.impl;

import ar.edu.utn.frba.dds.models.entity.consenso.AlgoConsenso;
import ar.edu.utn.frba.dds.models.entity.consenso.IConsenso;
import org.springframework.stereotype.Component;

@Component
public class AlgoritmosFactory {

    private final CMultiplesMencionesStrategy multiplesMenciones;
    private final CMayoriaSimpleStrategy simple;
    private final CMayoriaAbsolutaStrategy mayoria;
    private final SinAlgoritmoStrategy sinAlgoritmo;

    public AlgoritmosFactory(
        CMultiplesMencionesStrategy multiplesMenciones,
        CMayoriaSimpleStrategy simple,
        CMayoriaAbsolutaStrategy mayoria,
        SinAlgoritmoStrategy sinAlgoritmo) {
        this.multiplesMenciones = multiplesMenciones;
        this.simple = simple;
        this.mayoria = mayoria;
        this.sinAlgoritmo = sinAlgoritmo;
    }

    public IConsenso crear(AlgoConsenso algoritmo) {
        switch (algoritmo) {
            case MULTIPLES_MENCIONES:
                return multiplesMenciones;
            case SIMPLE:
                return simple;
            case MAYORIA:
                return mayoria;
            case NINGUNO:
                return sinAlgoritmo;
            default:
                throw new IllegalArgumentException("Algoritmo desconocido: " + algoritmo);
        }
    }
}


//public class AlgoritmosFactory {
//
//    public static IConsenso crear(AlgoConsenso algoritmo){
//        return switch (algoritmo){
//            case MULTIPLES_MENCIONES -> new CMultiplesMencionesStrategy();
//            case SIMPLE              -> new CMayoriaSimpleStrategy();
//            case MAYORIA             -> new CMayoriaAbsolutaStrategy();
//        };
//    }
//}
