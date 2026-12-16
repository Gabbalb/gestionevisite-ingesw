package it.unibs.visite.service;

import it.unibs.visite.domain.DominioException;
import it.unibs.visite.domain.Ruolo;
import it.unibs.visite.domain.Utente;
import it.unibs.visite.persistence.ArchivioDati;

import java.util.List;

/**
 * Servizio di autenticazione e gestione credenziali.
 */
public class AuthService {
    public static final String ADMIN_DEFAULT = "admin";

    private final ArchivioDati archivio;

    public AuthService(ArchivioDati archivio) {
        assert archivio != null : "archivio nullo";
        this.archivio = archivio;
        inizializzaAdminSeAssente();
    }

    private void inizializzaAdminSeAssente() {
        List<Utente> utenti = archivio.caricaUtenti();
        boolean haConfiguratore = utenti.stream().anyMatch(u -> u.getRuolo() == Ruolo.CONFIGURATORE);
        if (!haConfiguratore) {
            utenti.add(new Utente(ADMIN_DEFAULT, ADMIN_DEFAULT, Ruolo.CONFIGURATORE, null, true));
            archivio.salvaUtenti(utenti);
        }
    }

    /**
     * @pre username != null && password != null
     * @post result != null && result.isAttivo()
     */
    public Utente login(String username, String password) {
        assert username != null && password != null : "credenziali nulle";
        Utente u = archivio.caricaUtenti().stream()
                .filter(x -> x.getUsername().equals(username.trim()) && x.getPassword().equals(password))
                .findFirst()
                .orElseThrow(() -> new DominioException("Credenziali non valide"));
        if (!u.isAttivo()) {
            throw new DominioException("Account disabilitato");
        }
        assert u.isAttivo();
        return u;
    }

    /**
     * @pre usernameAttuale != null && nuovoUsername != null && nuovaPassword != null
     * @post !result.isPrimoAccesso()
     */
    public Utente cambiaCredenzialiPrimoAccesso(String usernameAttuale, String nuovoUsername, String nuovaPassword) {
        assert usernameAttuale != null && nuovoUsername != null && nuovaPassword != null : "parametri nulli";
        String nuovoUser = nuovoUsername.trim();
        if (nuovoUser.isBlank() || nuovoUser.equalsIgnoreCase(ADMIN_DEFAULT)) {
            throw new DominioException("Username non valido (non può essere vuoto o 'admin')");
        }
        if (nuovaPassword.isBlank()) {
            throw new DominioException("La password non può essere vuota");
        }
        List<Utente> utenti = archivio.caricaUtenti();
        boolean occupato = utenti.stream()
                .anyMatch(u -> !u.getUsername().equals(usernameAttuale)
                        && u.getUsername().equalsIgnoreCase(nuovoUser));
        if (occupato) {
            throw new DominioException("Username già in uso: " + nuovoUser);
        }
        Utente target = utenti.stream()
                .filter(u -> u.getUsername().equals(usernameAttuale))
                .findFirst()
                .orElseThrow(() -> new DominioException("Utente non trovato"));
        target.setUsername(nuovoUser);
        target.setPassword(nuovaPassword);
        target.setPrimoAccesso(false);
        archivio.salvaUtenti(utenti);
        assert !target.isPrimoAccesso();
        return target;
    }

    /**
     * @pre username != null && password != null
     */
    public void aggiungiConfiguratore(String username, String password) {
        assert username != null && password != null : "parametri nulli";
        String user = username.trim();
        if (user.isBlank() || password.isBlank()) {
            throw new DominioException("Username e password obbligatori");
        }
        List<Utente> utenti = archivio.caricaUtenti();
        if (utenti.stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(user))) {
            throw new DominioException("Username già in uso: " + user);
        }
        utenti.add(new Utente(user, password, Ruolo.CONFIGURATORE, null, false));
        archivio.salvaUtenti(utenti);
    }
}
