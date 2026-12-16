package it.unibs.visite.domain;

import java.time.LocalDate;

/**
 * Credenziali e stato di accesso di un utente del sistema.
 *
 * @inv username != null && !username.isBlank()
 * @inv password != null && !password.isBlank()
 * @inv ruolo != null
 */
public class Utente {
    private String username;
    private String password;
    private Ruolo ruolo;
    private String codice;
    private boolean primoAccesso;
    private boolean attivo;
    private LocalDate cancellatoIl;

    public Utente() {}

    /**
     * @pre username != null && !username.isBlank()
     * @pre password != null && !password.isBlank()
     * @pre ruolo != null
     */
    public Utente(String username, String password, Ruolo ruolo, String codice, boolean primoAccesso) {
        this.username = username.trim();
        this.password = password;
        this.ruolo = ruolo;
        this.codice = codice;
        this.primoAccesso = primoAccesso;
        this.attivo = true;
        checkInvarianti();
    }

    private void checkInvarianti() {
        assert username != null && !username.isBlank() : "username vuoto";
        assert password != null && !password.isBlank() : "password vuota";
        assert ruolo != null : "ruolo nullo";
    }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        assert username != null && !username.isBlank() : "username vuoto";
        this.username = username;
    }

    public String getPassword() { return password; }
    public void setPassword(String password) {
        assert password != null && !password.isBlank() : "password vuota";
        this.password = password;
    }

    public Ruolo getRuolo() { return ruolo; }
    public void setRuolo(Ruolo ruolo) { this.ruolo = ruolo; }

    public String getCodice() { return codice; }
    public void setCodice(String codice) { this.codice = codice; }

    public boolean isPrimoAccesso() { return primoAccesso; }
    public void setPrimoAccesso(boolean primoAccesso) { this.primoAccesso = primoAccesso; }

    public boolean isAttivo() { return attivo; }
    public void setAttivo(boolean attivo) { this.attivo = attivo; }

    public LocalDate getCancellatoIl() { return cancellatoIl; }
    public void setCancellatoIl(LocalDate cancellatoIl) { this.cancellatoIl = cancellatoIl; }
}
