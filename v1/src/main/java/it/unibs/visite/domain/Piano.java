package it.unibs.visite.domain;

/**
 * Piano di assistenza annuale (immutabile dopo Step 1).
 *
 * @inv nome != null && !nome.isBlank()
 * @inv maxVisiteAnno >= 1
 */
public record Piano(String nome, int maxVisiteAnno) {
    public Piano {
        assert nome != null && !nome.isBlank() : "nome piano vuoto";
        assert maxVisiteAnno >= 1 : "maxVisiteAnno < 1";
        nome = nome.trim();
    }
}
