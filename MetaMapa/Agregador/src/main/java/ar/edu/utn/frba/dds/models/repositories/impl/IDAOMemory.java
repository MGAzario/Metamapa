package ar.edu.utn.frba.dds.models.repositories.impl;

import ar.edu.utn.frba.dds.models.repositories.IDAO;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class IDAOMemory<T>  implements IDAO<T> {
  private final Map<Integer,  T> datosEnMemoria=new HashMap<>();
  private int id_actual = 0;

  @Override
  public T findById(int id){
    return datosEnMemoria.get(id);
  }

  @Override
  public List<T> findAll(){
    return new ArrayList<T>(datosEnMemoria.values());
  }

  @Override
  public Integer findIdByObject(T object){
    return datosEnMemoria.entrySet()
        .stream()
        .filter(o -> o.getValue().equals(object))
        .findFirst()
        .map(Map.Entry::getKey)
        .orElse(-1);
  }

  @Override
  public void save(T object){
    datosEnMemoria.put(id_actual++,object);
  }

  @Override
  public void delete(T object){
    datosEnMemoria.values().removeIf(o -> o.equals(object));
  }

  @Override
  public void modify(T object,T modifiedObject){
    Integer id = findIdByObject(object);
    if(id!=-1){
      datosEnMemoria.put(id, modifiedObject);
    }
  }
}