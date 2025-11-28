package ar.edu.utn.frba.dds.front.services;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TaskStatusManager {
    private final ConcurrentHashMap<String, String> estados = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, String> mensajes = new ConcurrentHashMap<>();

    public void iniciar(String id) { estados.put(id, "PROCESANDO"); }
    public void finalizar(String id) { estados.put(id, "LISTO"); }
    public void error(String id, String msg) { estados.put(id, "ERROR"); mensajes.put(id, msg); }

    public Map<String, String> getStatus(String id) {
        Map<String, String> map = new HashMap<>();
        map.put("estado", estados.getOrDefault(id, "DESCONOCIDO"));
        if (mensajes.containsKey(id)) map.put("mensaje", mensajes.get(id));
        return map;
    }
}