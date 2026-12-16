package it.unibs.visite.persistence;

import it.unibs.visite.domain.*;

import java.util.List;

/**
 * Contratto di persistenza per i dati annuali del sistema.
 */
public interface ArchivioDati {
    StatoSistema caricaStato();
    void salvaStato(StatoSistema stato);

    List<Utente> caricaUtenti();
    void salvaUtenti(List<Utente> utenti);

    List<Area> caricaAree();
    void salvaAree(List<Area> aree);

    List<TipoVisita> caricaTipiVisita();
    void salvaTipiVisita(List<TipoVisita> tipi);

    List<Piano> caricaPiani();
    void salvaPiani(List<Piano> piani);

    List<Iscritto> caricaIscritti();
    void salvaIscritti(List<Iscritto> iscritti);

    List<Specialista> caricaSpecialisti();
    void salvaSpecialisti(List<Specialista> specialisti);
}
