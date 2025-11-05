package ar.edu.utn.frba.dds.exceptions;

public class DuplicateUserException extends RuntimeException {

    public DuplicateUserException(String username) {
        super("El usuario " + username + " ya existe");
    }
}
