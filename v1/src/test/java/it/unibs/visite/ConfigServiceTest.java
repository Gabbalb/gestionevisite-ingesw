package it.unibs.visite;

import it.unibs.visite.domain.*;
import it.unibs.visite.persistence.ArchivioJson;
import it.unibs.visite.service.AuthService;
import it.unibs.visite.service.ConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConfigServiceTest {

    @TempDir
    Path tempDir;

    private Clock clock;
    private ArchivioJson archivio;
    private AuthService auth;
    private ConfigService config;

    @BeforeEach
    void setup() {
        clock = Clock.fixed(Instant.parse("2026-03-02T09:00:00Z"), ZoneId.of("Europe/Rome"));
        archivio = new ArchivioJson(tempDir, clock);
        auth = new AuthService(archivio);
        config = new ConfigService(archivio, clock);
    }

    @Test
    void primoLoginAdminECambioCredenziali() {
        Utente u = auth.login("admin", "admin");
        assertTrue(u.isPrimoAccesso());
        assertThrows(DominioException.class, () ->
                auth.cambiaCredenzialiPrimoAccesso("admin", "admin", "nuovaPass"));

        Utente aggiornato = auth.cambiaCredenzialiPrimoAccesso("admin", "cfg1", "pass1");
        assertFalse(aggiornato.isPrimoAccesso());
        assertEquals("cfg1", aggiornato.getUsername());
        assertThrows(DominioException.class, () -> auth.login("admin", "admin"));
        assertNotNull(auth.login("cfg1", "pass1"));
    }

    @Test
    void vincoliStep1EImmutabilita() {
        config.aggiungiArea("Nord", List.of("Brescia", "Bergamo"));
        assertThrows(DominioException.class, () ->
                config.aggiungiArea("Ovest", List.of("Bergamo", "Milano")));

        config.aggiungiPiano("Base", 3);
        assertThrows(DominioException.class, () ->
                config.aggiungiPiano("Altro", 3));

        assertThrows(DominioException.class, () -> config.chiudiStep1()); // manca TipoVisita
        config.aggiungiTipoVisita("Cardiologia", 30);
        config.chiudiStep1();

        assertThrows(DominioException.class, () ->
                config.aggiungiArea("Sud", List.of("Roma")));
    }

    @Test
    void coperturaStep2EPersistenzaTraSessioni() {
        config.aggiungiArea("Nord", List.of("Brescia"));
        config.aggiungiArea("Sud", List.of("Desenzano"));
        config.aggiungiTipoVisita("Cardiologia", 30);
        config.aggiungiPiano("Base", 2);
        config.chiudiStep1();

        assertThrows(DominioException.class, () ->
                config.aggiungiSpecialista("SP1", "Cardiologia", "Nord",
                        List.of(new Sede("Amb1", "Desenzano")), 240));
        assertThrows(DominioException.class, () ->
                config.aggiungiSpecialista("SP1", "Cardiologia", "Nord",
                        List.of(new Sede("Amb1", "Brescia")), 481));

        config.aggiungiSpecialista("SP1", "Cardiologia", "Nord",
                List.of(new Sede("Amb1", "Brescia")), 240);
        assertEquals(1, config.coppieMancanti().size());
        assertThrows(DominioException.class, () -> config.chiudiInizializzazione());

        config.aggiungiSpecialista("SP2", "Cardiologia", "Sud",
                List.of(new Sede("Amb2", "Desenzano")), 300);
        config.chiudiInizializzazione();

        // Verifica persistenza in nuova sessione
        ConfigService nuovaSessione = new ConfigService(new ArchivioJson(tempDir, clock), clock);
        assertTrue(nuovaSessione.getStato().isInizializzato());
        assertEquals(2, nuovaSessione.elencaSpecialisti().size());
    }

    @Test
    void cancellazioniPostInizializzazioneBloccateSeViolanoVincoli() {
        config.aggiungiArea("Nord", List.of("Brescia", "Iseo"));
        config.aggiungiTipoVisita("Oculistica", 20);
        config.aggiungiPiano("Base", 4);
        config.chiudiStep1();

        config.aggiungiSpecialista("SP1", "Oculistica", "Nord",
                List.of(new Sede("S1", "Brescia")), 240);
        config.chiudiInizializzazione();

        // Unico specialista e unica sede: entrambe le cancellazioni bloccate
        assertThrows(DominioException.class, () -> config.cancellaSpecialista("SP1"));
        assertThrows(DominioException.class, () -> config.rimuoviSedeSpecialista("SP1", "S1"));

        // Aggiungo una seconda sede e un secondo specialista -> ora rimozione consentita
        config.aggiungiSedeSpecialista("SP1", new Sede("S2", "Iseo"));
        config.rimuoviSedeSpecialista("SP1", "S1");

        config.aggiungiSpecialista("SP2", "Oculistica", "Nord",
                List.of(new Sede("S3", "Brescia")), 180);
        config.cancellaSpecialista("SP1");
        assertEquals(1, config.elencaSpecialisti().size());
    }
}
