package it.unibs.visite.domain;

/**
 * Tipologia di visita specialistica (immutabile dopo Step 1).
 *
 * @inv nome != null && !nome.isBlank()
 * @inv durataMinuti > 0
 */
public record TipoVisita(String nome, int durataMinuti) {
    public TipoVisita {
        assert nome != null && !nome.isBlank() : "nome tipo visita vuoto";
        assert durataMinuti > 0 : "durata non positiva";
        nome = nome.trim();
    }
}
