package it.unibs.visite.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Specialista assegnato a un tipo di visita e a un'area, con almeno una sede.
 *
 * @inv codice != null && !codice.isBlank()
 * @inv tipoVisita != null && !tipoVisita.isBlank()
 * @inv area != null && !area.isBlank()
 * @inv sedi != null && !sedi.isEmpty()
 * @inv maxMinutiGiorno >= 1 && maxMinutiGiorno <= 480
 */
public class Specialista {
    public static final int MAX_MINUTI_GIORNO = 480;

    private String codice;
    private String tipoVisita;
    private String area;
    private List<Sede> sedi = new ArrayList<>();
    private int maxMinutiGiorno;
    private boolean attivo;
    private LocalDate cancellatoIl;

    public Specialista() {}

    /**
     * @pre codice != null && !codice.isBlank()
     * @pre tipoVisita != null && !tipoVisita.isBlank()
     * @pre area != null && !area.isBlank()
     * @pre sedi != null && !sedi.isEmpty()
     * @pre maxMinutiGiorno >= 1 && maxMinutiGiorno <= MAX_MINUTI_GIORNO
     */
    public Specialista(String codice, String tipoVisita, String area, List<Sede> sedi, int maxMinutiGiorno) {
        this.codice = codice.trim();
        this.tipoVisita = tipoVisita.trim();
        this.area = area.trim();
        this.sedi = new ArrayList<>(sedi);
        this.maxMinutiGiorno = maxMinutiGiorno;
        this.attivo = true;
        checkInvarianti();
    }

    private void checkInvarianti() {
        assert codice != null && !codice.isBlank() : "codice specialista vuoto";
        assert tipoVisita != null && !tipoVisita.isBlank() : "tipoVisita vuoto";
        assert area != null && !area.isBlank() : "area vuota";
        assert sedi != null && !sedi.isEmpty() : "sedi vuote";
        assert maxMinutiGiorno >= 1 && maxMinutiGiorno <= MAX_MINUTI_GIORNO : "maxMinutiGiorno fuori range";
    }

    public void aggiungiSede(Sede sede) {
        assert sede != null : "sede nulla";
        if (sedi.stream().anyMatch(s -> s.nome().equalsIgnoreCase(sede.nome()))) {
            throw new DominioException("Sede già presente: " + sede.nome());
        }
        sedi.add(sede);
        checkInvarianti();
    }

    public void rimuoviSede(String nomeSede) {
        if (sedi.size() <= 1) {
            throw new DominioException("Impossibile rimuovere l'ultima sede dello specialista");
        }
        boolean rimossa = sedi.removeIf(s -> s.nome().equalsIgnoreCase(nomeSede.trim()));
        if (!rimossa) {
            throw new DominioException("Sede non trovata: " + nomeSede);
        }
        checkInvarianti();
    }

    public String getCodice() { return codice; }
    public void setCodice(String codice) { this.codice = codice; }

    public String getTipoVisita() { return tipoVisita; }
    public void setTipoVisita(String tipoVisita) { this.tipoVisita = tipoVisita; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public List<Sede> getSedi() { return Collections.unmodifiableList(sedi); }
    public void setSedi(List<Sede> sedi) { this.sedi = new ArrayList<>(sedi); }

    public int getMaxMinutiGiorno() { return maxMinutiGiorno; }
    public void setMaxMinutiGiorno(int maxMinutiGiorno) { this.maxMinutiGiorno = maxMinutiGiorno; }

    public boolean isAttivo() { return attivo; }
    public void setAttivo(boolean attivo) { this.attivo = attivo; }

    public LocalDate getCancellatoIl() { return cancellatoIl; }
    public void setCancellatoIl(LocalDate cancellatoIl) { this.cancellatoIl = cancellatoIl; }
}
