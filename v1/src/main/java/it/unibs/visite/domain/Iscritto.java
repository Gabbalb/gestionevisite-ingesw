package it.unibs.visite.domain;

/**
 * Fruitore iscritto al servizio.
 *
 * @inv codice != null && !codice.isBlank()
 * @inv piano != null && !piano.isBlank()
 * @inv area != null && !area.isBlank()
 * @inv visiteUsufruite >= 0
 */
public class Iscritto {
    private String codice;
    private String piano;
    private String area;
    private int visiteUsufruite;
    private boolean attivo;

    public Iscritto() {}

    /**
     * @pre codice != null && !codice.isBlank()
     * @pre piano != null && !piano.isBlank()
     * @pre area != null && !area.isBlank()
     */
    public Iscritto(String codice, String piano, String area) {
        this.codice = codice.trim();
        this.piano = piano.trim();
        this.area = area.trim();
        this.visiteUsufruite = 0;
        this.attivo = true;
        checkInvarianti();
    }

    private void checkInvarianti() {
        assert codice != null && !codice.isBlank() : "codice iscritto vuoto";
        assert piano != null && !piano.isBlank() : "piano vuoto";
        assert area != null && !area.isBlank() : "area vuota";
        assert visiteUsufruite >= 0 : "visiteUsufruite negative";
    }

    public String getCodice() { return codice; }
    public void setCodice(String codice) { this.codice = codice; }

    public String getPiano() { return piano; }
    public void setPiano(String piano) { this.piano = piano; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public int getVisiteUsufruite() { return visiteUsufruite; }
    public void setVisiteUsufruite(int visiteUsufruite) {
        this.visiteUsufruite = visiteUsufruite;
        checkInvarianti();
    }

    public boolean isAttivo() { return attivo; }
    public void setAttivo(boolean attivo) { this.attivo = attivo; }
}
