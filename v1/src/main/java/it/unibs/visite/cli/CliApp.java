package it.unibs.visite.cli;

import it.unibs.visite.domain.*;
import it.unibs.visite.service.AuthService;
import it.unibs.visite.service.ConfigService;

import java.util.ArrayList;
import java.util.List;

/**
 * Interfaccia testuale V1 (Configuratore).
 */
public class CliApp {
    private final ConsoleIO io;
    private final AuthService auth;
    private final ConfigService config;

    public CliApp(ConsoleIO io, AuthService auth, ConfigService config) {
        assert io != null && auth != null && config != null;
        this.io = io;
        this.auth = auth;
        this.config = config;
    }

    public void avvia() {
        io.println("=== Sistema Prenotazione Visite (V1) ===");
        while (true) {
            String cmd = io.leggiTesto("[1] Login  [0] Esci");
            if ("0".equals(cmd)) {
                return;
            }
            if ("1".equals(cmd)) {
                eseguiLogin();
            }
        }
    }

    private void eseguiLogin() {
        String user = io.leggiTesto("Username");
        String pass = io.leggiTesto("Password");
        try {
            Utente u = auth.login(user, pass);
            if (u.isPrimoAccesso()) {
                io.println("Primo accesso: impostare credenziali personali.");
                String nuovoUser = io.leggiTesto("Nuovo username");
                String nuovaPass = io.leggiTesto("Nuova password");
                u = auth.cambiaCredenzialiPrimoAccesso(u.getUsername(), nuovoUser, nuovaPass);
                io.println("Credenziali aggiornate.");
            }
            if (u.getRuolo() == Ruolo.CONFIGURATORE) {
                menuConfiguratore();
            }
        } catch (DominioException e) {
            io.println("Errore: " + e.getMessage());
        }
    }

    private void menuConfiguratore() {
        while (true) {
            StatoSistema stato = config.getStato();
            if (!stato.isStep1Completato()) {
                if (!menuStep1()) return;
            } else if (!stato.isInizializzato()) {
                if (!menuStep2Init()) return;
            } else {
                if (!menuPostInit()) return;
            }
        }
    }

    private boolean menuStep1() {
        io.println("\n--- Configurazione Step 1 (Immutabile) ---");
        io.println("1. Aggiungi area territoriale");
        io.println("2. Aggiungi tipo visita");
        io.println("3. Aggiungi piano assistenza");
        io.println("4. Visualizza dati");
        io.println("5. Chiudi Step 1");
        io.println("0. Logout");
        String sc = io.leggiTesto("Scelta");
        try {
            switch (sc) {
                case "1" -> config.aggiungiArea(io.leggiTesto("Nome area"), io.leggiLista("Comuni"));
                case "2" -> config.aggiungiTipoVisita(io.leggiTesto("Nome tipo visita"), io.leggiIntero("Durata (min)"));
                case "3" -> config.aggiungiPiano(io.leggiTesto("Nome piano"), io.leggiIntero("Max visite/anno"));
                case "4" -> stampaTuttiIDati();
                case "5" -> { config.chiudiStep1(); io.println("Step 1 completato."); }
                case "0" -> { return false; }
                default -> io.println("Scelta non valida.");
            }
        } catch (DominioException e) {
            io.println("Errore: " + e.getMessage());
        }
        return true;
    }

    private boolean menuStep2Init() {
        io.println("\n--- Configurazione Step 2 (Inizializzazione) ---");
        List<CoppiaTipoArea> mancanti = config.coppieMancanti();
        if (mancanti.isEmpty()) {
            io.println("Copertura completa. Puoi chiudere l'inizializzazione.");
        } else {
            io.println("Coppie (Tipo, Area) scoperte: " + mancanti.size());
            mancanti.forEach(c -> io.println(" - " + c.tipoVisita() + " / " + c.area()));
        }
        io.println("1. Aggiungi iscritto");
        io.println("2. Aggiungi specialista");
        io.println("3. Aggiungi sede a specialista");
        io.println("4. Visualizza dati");
        io.println("5. Chiudi inizializzazione");
        io.println("0. Logout");
        String sc = io.leggiTesto("Scelta");
        try {
            switch (sc) {
                case "1" -> aggiungiIscrittoCli();
                case "2" -> aggiungiSpecialistaCli();
                case "3" -> aggiungiSedeCli();
                case "4" -> stampaTuttiIDati();
                case "5" -> { config.chiudiInizializzazione(); io.println("Inizializzazione completata."); }
                case "0" -> { return false; }
                default -> io.println("Scelta non valida.");
            }
        } catch (DominioException e) {
            io.println("Errore: " + e.getMessage());
        }
        return true;
    }

    private boolean menuPostInit() {
        io.println("\n--- Menu Configuratore ---");
        io.println("1. Aggiungi iscritto");
        io.println("2. Cancella iscritto");
        io.println("3. Aggiungi specialista");
        io.println("4. Cancella specialista");
        io.println("5. Aggiungi sede a specialista");
        io.println("6. Rimuovi sede da specialista");
        io.println("7. Visualizza tutti i dati");
        io.println("8. Aggiungi configuratore");
        io.println("0. Logout");
        String sc = io.leggiTesto("Scelta");
        try {
            switch (sc) {
                case "1" -> aggiungiIscrittoCli();
                case "2" -> config.cancellaIscritto(io.leggiTesto("Codice iscritto"));
                case "3" -> aggiungiSpecialistaCli();
                case "4" -> config.cancellaSpecialista(io.leggiTesto("Codice specialista"));
                case "5" -> aggiungiSedeCli();
                case "6" -> config.rimuoviSedeSpecialista(
                        io.leggiTesto("Codice specialista"), io.leggiTesto("Nome sede"));
                case "7" -> stampaTuttiIDati();
                case "8" -> auth.aggiungiConfiguratore(
                        io.leggiTesto("Nuovo username"), io.leggiTesto("Password"));
                case "0" -> { return false; }
                default -> io.println("Scelta non valida.");
            }
        } catch (DominioException e) {
            io.println("Errore: " + e.getMessage());
        }
        return true;
    }

    private void aggiungiIscrittoCli() {
        config.aggiungiIscritto(
                io.leggiTesto("Codice iscritto"),
                io.leggiTesto("Piano"),
                io.leggiTesto("Area"));
    }

    private void aggiungiSpecialistaCli() {
        String cod = io.leggiTesto("Codice specialista");
        String tipo = io.leggiTesto("Tipo visita");
        String area = io.leggiTesto("Area");
        int maxMin = io.leggiIntero("Max minuti/giorno (<= 480)");
        int nSedi = io.leggiIntero("Numero sedi (>= 1)");
        List<Sede> sedi = new ArrayList<>();
        for (int i = 0; i < nSedi; i++) {
            String nome = io.leggiTesto("Nome sede " + (i + 1));
            String comune = io.leggiTesto("Comune sede " + (i + 1));
            sedi.add(new Sede(nome, comune));
        }
        config.aggiungiSpecialista(cod, tipo, area, sedi, maxMin);
    }

    private void aggiungiSedeCli() {
        String cod = io.leggiTesto("Codice specialista");
        String nome = io.leggiTesto("Nome sede");
        String comune = io.leggiTesto("Comune sede");
        config.aggiungiSedeSpecialista(cod, new Sede(nome, comune));
    }

    private void stampaTuttiIDati() {
        io.println("\n[Aree]");
        config.elencaAree().forEach(a -> io.println(" - " + a.nome() + ": " + a.comuni()));
        io.println("[Tipi visita]");
        config.elencaTipiVisita().forEach(t -> io.println(" - " + t.nome() + " (" + t.durataMinuti() + " min)"));
        io.println("[Piani]");
        config.elencaPiani().forEach(p -> io.println(" - " + p.nome() + " (max " + p.maxVisiteAnno() + "/anno)"));
        io.println("[Iscritti]");
        config.elencaIscritti().forEach(i -> io.println(" - " + i.getCodice() + " | piano=" + i.getPiano()
                + " | area=" + i.getArea() + " | usufruite=" + i.getVisiteUsufruite()));
        io.println("[Specialisti]");
        config.elencaSpecialisti().forEach(s -> io.println(" - " + s.getCodice() + " | tipo=" + s.getTipoVisita()
                + " | area=" + s.getArea() + " | maxMin=" + s.getMaxMinutiGiorno() + " | sedi=" + s.getSedi()));
    }
}
