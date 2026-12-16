package it.unibs.visite.domain;

import java.util.List;

/**
 * Area territoriale con i relativi comuni (immutabile dopo Step 1).
 *
 * @inv nome != null && !nome.isBlank()
 * @inv comuni != null && !comuni.isEmpty()
 */
public record Area(String nome, List<String> comuni) {
    public Area {
        assert nome != null && !nome.isBlank() : "nome area vuoto";
        assert comuni != null && !comuni.isEmpty() : "comuni vuoti";
        nome = nome.trim();
        comuni = comuni.stream().map(String::trim).distinct().toList();
        assert !comuni.isEmpty() : "comuni vuoti";
    }

    public boolean contieneComune(String comune) {
        return comune != null && comuni.stream().anyMatch(c -> c.equalsIgnoreCase(comune.trim()));
    }
}
