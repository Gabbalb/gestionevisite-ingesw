package it.unibs.visite.domain;

public record CoppiaTipoArea(String tipoVisita, String area) {
    public CoppiaTipoArea {
        assert tipoVisita != null && !tipoVisita.isBlank();
        assert area != null && !area.isBlank();
    }
}
