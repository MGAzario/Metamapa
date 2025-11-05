package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.services.IHechoService;
import ar.edu.utn.frba.dds.services.INormalizadorService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CHechoService implements IHechoService {
  private final IHechoRepository hechoRepository;
  private final INormalizadorService normalizadorService;

  public CHechoService(IHechoRepository hechoRepository, INormalizadorService normalizadorService) {
    this.hechoRepository = hechoRepository;
    this.normalizadorService = normalizadorService;
  }

  @Override
  public Hecho guardarHecho(Hecho hecho) {
    Hecho hechoNormalizado = normalizadorService.normalizarHecho(hecho);
    return hechoRepository.save(hechoNormalizado);
  }

  @Override
  public List<Hecho> listarHechos() {
    return hechoRepository.findAll();
  }

  @Override
  public Optional<Hecho> buscarPorId(Long id) {
    return hechoRepository.findById(id);
  }
}
