package it.unibs.visite.domain;

/**
 * Stato persistente dell'inizializzazione di sistema.
 *
 * @inv !inizializzato || step1Completato
 */
public class StatoSistema {
    private boolean step1Completato;
    private boolean inizializzato;

    public StatoSistema() {}

    public StatoSistema(boolean step1Completato, boolean inizializzato) {
        this.step1Completato = step1Completato;
        this.inizializzato = inizializzato;
        assert !inizializzato || step1Completato : "inizializzato richiede step1Completato";
    }

    public boolean isStep1Completato() { return step1Completato; }
    public void setStep1Completato(boolean step1Completato) { this.step1Completato = step1Completato; }

    public boolean isInizializzato() { return inizializzato; }
    public void setInizializzato(boolean inizializzato) { this.inizializzato = inizializzato; }
}
