package it.unibs.visite.domain;

/**
 * Eccezione base per violazioni di regole di dominio.
 */
public class DominioException extends RuntimeException {
    public DominioException(String messaggio) {
        super(messaggio);
    }
}
