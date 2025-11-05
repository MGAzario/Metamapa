package ar.edu.utn.frba.dds.models.repositories;

import java.util.List;

public interface IDAO <T> {
  public T findById(int id);
  public Integer findIdByObject(T object);
  public List<T> findAll();
  public void save(T object);
  public void delete(T object);
  public void modify(T object,T modifiedObject);
}
