package ar.edu.utn.frba.dds.services;

import reactor.core.publisher.Mono;

public interface iLoginService {
  Mono<Void> login(String mail, String password);
}
