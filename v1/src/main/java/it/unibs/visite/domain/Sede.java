package it.unibs.visite.domain;

/**
 * Sede ambulatoriale associata a uno specialista in un comune della sua area.
 *
 * @inv nome != null && !nome.isBlank()
 * @inv comune != null && !comune.isBlank()
 */
public record Sede(String nome, String comune) {
    public Sede {
        assert nome != null && !nome.isBlank() : "nome sede vuoto";
        assert comune != null && !comune.isBlank() : "comune sede vuoto";
        nome = nome.trim();
        comune = comune.trim();
    }
}
