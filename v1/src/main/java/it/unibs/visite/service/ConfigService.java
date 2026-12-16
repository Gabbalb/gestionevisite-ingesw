package it.unibs.visite.service;

import it.unibs.visite.domain.*;
import it.unibs.visite.persistence.ArchivioDati;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servizio di configurazione e inizializzazione (V1).
 */
public class ConfigService {
    private final ArchivioDati archivio;
    private final Clock clock;

    public ConfigService(ArchivioDati archivio, Clock clock) {
        assert archivio != null && clock != null : "dipendenze nulle";
        this.archivio = archivio;
        this.clock = clock;
    }

    public Clock getClock() { return clock; }
    public StatoSistema getStato() { return archivio.caricaStato(); }

    // --- Step 1 (immutabile dopo chiusura) ---

    /**
     * @pre nome != null && comuni != null
     */
    public void aggiungiArea(String nome, List<String> comuni) {
        assert nome != null && comuni != null : "parametri nulli";
        richiediStep1Aperto();
        if (nome.isBlank() || comuni.isEmpty()) {
            throw new DominioException("Nome area e almeno un comune obbligatori");
        }
        List<String> comuniPuliti = comuni.stream().map(String::trim).filter(s -> !s.isBlank()).distinct().toList();
        if (comuniPuliti.isEmpty()) {
            throw new DominioException("Specificare almeno un comune valido");
        }
        List<Area> aree = archivio.caricaAree();
        if (aree.stream().anyMatch(a -> a.nome().equalsIgnoreCase(nome.trim()))) {
            throw new DominioException("Area già esistente: " + nome);
        }
        for (String c : comuniPuliti) {
            for (Area a : aree) {
                if (a.contieneComune(c)) {
                    throw new DominioException("Comune '" + c + "' già assegnato all'area '" + a.nome() + "'");
                }
            }
        }
        aree.add(new Area(nome, comuniPuliti));
        archivio.salvaAree(aree);
    }

    /**
     * @pre nome != null
     */
    public void aggiungiTipoVisita(String nome, int durataMinuti) {
        assert nome != null : "nome nullo";
        richiediStep1Aperto();
        if (nome.isBlank() || durataMinuti <= 0) {
            throw new DominioException("Nome valido e durata > 0 obbligatori");
        }
        List<TipoVisita> tipi = archivio.caricaTipiVisita();
        if (tipi.stream().anyMatch(t -> t.nome().equalsIgnoreCase(nome.trim()))) {
            throw new DominioException("Tipo visita già esistente: " + nome);
        }
        tipi.add(new TipoVisita(nome, durataMinuti));
        archivio.salvaTipiVisita(tipi);
    }

    /**
     * @pre nome != null
     */
    public void aggiungiPiano(String nome, int maxVisiteAnno) {
        assert nome != null : "nome nullo";
        richiediStep1Aperto();
        if (nome.isBlank() || maxVisiteAnno < 1) {
            throw new DominioException("Nome valido e maxVisiteAnno >= 1 obbligatori");
        }
        List<Piano> piani = archivio.caricaPiani();
        if (piani.stream().anyMatch(p -> p.nome().equalsIgnoreCase(nome.trim()))) {
            throw new DominioException("Piano già esistente: " + nome);
        }
        if (piani.stream().anyMatch(p -> p.maxVisiteAnno() == maxVisiteAnno)) {
            throw new DominioException("Esiste già un piano con maxVisiteAnno = " + maxVisiteAnno);
        }
        piani.add(new Piano(nome, maxVisiteAnno));
        archivio.salvaPiani(piani);
    }

    /**
     * @post getStato().isStep1Completato()
     */
    public void chiudiStep1() {
        richiediStep1Aperto();
        if (archivio.caricaAree().isEmpty()
                || archivio.caricaTipiVisita().isEmpty()
                || archivio.caricaPiani().isEmpty()) {
            throw new DominioException("Step 1 incompleto: servono almeno 1 area, 1 tipo visita e 1 piano");
        }
        StatoSistema stato = archivio.caricaStato();
        stato.setStep1Completato(true);
        archivio.salvaStato(stato);
        assert getStato().isStep1Completato();
    }

    // --- Step 2 e gestione post-inizializzazione ---

    /**
     * @pre codice != null && nomePiano != null && nomeArea != null
     */
    public void aggiungiIscritto(String codice, String nomePiano, String nomeArea) {
        assert codice != null && nomePiano != null && nomeArea != null : "parametri nulli";
        richiediStep1Completato();
        if (codice.isBlank()) {
            throw new DominioException("Codice iscritto obbligatorio");
        }
        String cod = codice.trim();
        verificaCodiceUnivoco(cod);
        Piano piano = archivio.caricaPiani().stream()
                .filter(p -> p.nome().equalsIgnoreCase(nomePiano.trim()))
                .findFirst()
                .orElseThrow(() -> new DominioException("Piano non trovato: " + nomePiano));
        Area area = trovaArea(nomeArea);

        List<Iscritto> iscritti = archivio.caricaIscritti();
        iscritti.add(new Iscritto(cod, piano.nome(), area.nome()));
        archivio.salvaIscritti(iscritti);
    }

    /**
     * @pre codice != null
     */
    public void cancellaIscritto(String codice) {
        assert codice != null : "codice nullo";
        richiediInizializzato();
        List<Iscritto> iscritti = archivio.caricaIscritti();
        boolean rimosso = iscritti.removeIf(i -> i.getCodice().equalsIgnoreCase(codice.trim()));
        if (!rimosso) {
            throw new DominioException("Iscritto non trovato: " + codice);
        }
        archivio.salvaIscritti(iscritti);
    }

    /**
     * @pre codice != null && nomeTipoVisita != null && nomeArea != null && sedi != null
     */
    public void aggiungiSpecialista(String codice, String nomeTipoVisita, String nomeArea,
                                    List<Sede> sedi, int maxMinutiGiorno) {
        assert codice != null && nomeTipoVisita != null && nomeArea != null && sedi != null : "parametri nulli";
        richiediStep1Completato();
        if (codice.isBlank()) {
            throw new DominioException("Codice specialista obbligatorio");
        }
        if (sedi.isEmpty()) {
            throw new DominioException("Specificare almeno una sede");
        }
        if (maxMinutiGiorno < 1 || maxMinutiGiorno > Specialista.MAX_MINUTI_GIORNO) {
            throw new DominioException("Disponibilità giornaliera deve essere tra 1 e 480 minuti");
        }
        String cod = codice.trim();
        verificaCodiceUnivoco(cod);

        TipoVisita tipo = archivio.caricaTipiVisita().stream()
                .filter(t -> t.nome().equalsIgnoreCase(nomeTipoVisita.trim()))
                .findFirst()
                .orElseThrow(() -> new DominioException("Tipo visita non trovato: " + nomeTipoVisita));
        Area area = trovaArea(nomeArea);
        for (Sede s : sedi) {
            if (!area.contieneComune(s.comune())) {
                throw new DominioException("Il comune '" + s.comune() + "' della sede '" + s.nome()
                        + "' non appartiene all'area '" + area.nome() + "'");
            }
        }
        List<Specialista> specialisti = archivio.caricaSpecialisti();
        specialisti.add(new Specialista(cod, tipo.nome(), area.nome(), sedi, maxMinutiGiorno));
        archivio.salvaSpecialisti(specialisti);
    }

    /**
     * @pre codice != null
     */
    public void cancellaSpecialista(String codice) {
        assert codice != null : "codice nullo";
        richiediInizializzato();
        List<Specialista> specialisti = archivio.caricaSpecialisti();
        Specialista target = specialisti.stream()
                .filter(s -> s.isAttivo() && s.getCodice().equalsIgnoreCase(codice.trim()))
                .findFirst()
                .orElseThrow(() -> new DominioException("Specialista attivo non trovato: " + codice));

        long altriCoprenti = specialisti.stream()
                .filter(s -> s.isAttivo()
                        && !s.getCodice().equalsIgnoreCase(target.getCodice())
                        && s.getTipoVisita().equals(target.getTipoVisita())
                        && s.getArea().equals(target.getArea()))
                .count();
        if (altriCoprenti == 0) {
            throw new DominioException("Cancellazione bloccata: unico specialista per ("
                    + target.getTipoVisita() + ", " + target.getArea() + ")");
        }
        specialisti.remove(target);
        archivio.salvaSpecialisti(specialisti);
    }

    /**
     * @pre codiceSpecialista != null && sede != null
     */
    public void aggiungiSedeSpecialista(String codiceSpecialista, Sede sede) {
        assert codiceSpecialista != null && sede != null : "parametri nulli";
        richiediStep1Completato();
        List<Specialista> specialisti = archivio.caricaSpecialisti();
        Specialista target = trovaSpecialista(specialisti, codiceSpecialista);
        Area area = trovaArea(target.getArea());
        if (!area.contieneComune(sede.comune())) {
            throw new DominioException("Comune '" + sede.comune() + "' non appartiene all'area '" + area.nome() + "'");
        }
        target.aggiungiSede(sede);
        archivio.salvaSpecialisti(specialisti);
    }

    /**
     * @pre codiceSpecialista != null && nomeSede != null
     */
    public void rimuoviSedeSpecialista(String codiceSpecialista, String nomeSede) {
        assert codiceSpecialista != null && nomeSede != null : "parametri nulli";
        richiediInizializzato();
        List<Specialista> specialisti = archivio.caricaSpecialisti();
        Specialista target = trovaSpecialista(specialisti, codiceSpecialista);
        target.rimuoviSede(nomeSede);
        archivio.salvaSpecialisti(specialisti);
    }

    public List<CoppiaTipoArea> coppieMancanti() {
        List<TipoVisita> tipi = archivio.caricaTipiVisita();
        List<Area> aree = archivio.caricaAree();
        List<Specialista> specialisti = archivio.caricaSpecialisti();
        List<CoppiaTipoArea> mancanti = new ArrayList<>();
        for (TipoVisita t : tipi) {
            for (Area a : aree) {
                boolean coperto = specialisti.stream()
                        .anyMatch(s -> s.isAttivo() && s.getTipoVisita().equals(t.nome()) && s.getArea().equals(a.nome()));
                if (!coperto) {
                    mancanti.add(new CoppiaTipoArea(t.nome(), a.nome()));
                }
            }
        }
        return mancanti;
    }

    /**
     * @post getStato().isInizializzato() && coppieMancanti().isEmpty()
     */
    public void chiudiInizializzazione() {
        richiediStep1Completato();
        StatoSistema stato = archivio.caricaStato();
        if (stato.isInizializzato()) {
            return;
        }
        List<CoppiaTipoArea> mancanti = coppieMancanti();
        if (!mancanti.isEmpty()) {
            String elenco = mancanti.stream()
                    .map(c -> "(" + c.tipoVisita() + ", " + c.area() + ")")
                    .collect(Collectors.joining(", "));
            throw new DominioException("Copertura incompleta. Coppie mancanti: " + elenco);
        }
        stato.setInizializzato(true);
        archivio.salvaStato(stato);
        assert getStato().isInizializzato() && coppieMancanti().isEmpty();
    }

    // --- Visualizzazione (sempre attiva) ---

    public List<Area> elencaAree() { return List.copyOf(archivio.caricaAree()); }
    public List<TipoVisita> elencaTipiVisita() { return List.copyOf(archivio.caricaTipiVisita()); }
    public List<Piano> elencaPiani() { return List.copyOf(archivio.caricaPiani()); }
    public List<Iscritto> elencaIscritti() { return List.copyOf(archivio.caricaIscritti()); }
    public List<Specialista> elencaSpecialisti() { return List.copyOf(archivio.caricaSpecialisti()); }

    // --- Helper interni ---

    private void richiediStep1Aperto() {
        if (archivio.caricaStato().isStep1Completato()) {
            throw new DominioException("Step 1 già completato e immutabile");
        }
    }

    private void richiediStep1Completato() {
        if (!archivio.caricaStato().isStep1Completato()) {
            throw new DominioException("Completare prima lo Step 1");
        }
    }

    private void richiediInizializzato() {
        if (!archivio.caricaStato().isInizializzato()) {
            throw new DominioException("Operazione non consentita prima del completamento dell'inizializzazione");
        }
    }

    private Area trovaArea(String nomeArea) {
        return archivio.caricaAree().stream()
                .filter(a -> a.nome().equalsIgnoreCase(nomeArea.trim()))
                .findFirst()
                .orElseThrow(() -> new DominioException("Area non trovata: " + nomeArea));
    }

    private Specialista trovaSpecialista(List<Specialista> lista, String codice) {
        return lista.stream()
                .filter(s -> s.isAttivo() && s.getCodice().equalsIgnoreCase(codice.trim()))
                .findFirst()
                .orElseThrow(() -> new DominioException("Specialista non trovato: " + codice));
    }

    private void verificaCodiceUnivoco(String codice) {
        boolean usatoDaIscritto = archivio.caricaIscritti().stream()
                .anyMatch(i -> i.getCodice().equalsIgnoreCase(codice));
        boolean usatoDaSpec = archivio.caricaSpecialisti().stream()
                .anyMatch(s -> s.getCodice().equalsIgnoreCase(codice));
        if (usatoDaIscritto || usatoDaSpec) {
            throw new DominioException("Codice già presente: " + codice);
        }
    }
}
