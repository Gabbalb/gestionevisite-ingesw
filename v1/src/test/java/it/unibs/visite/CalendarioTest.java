package it.unibs.visite;

import it.unibs.visite.domain.Calendario;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalendarioTest {

    @Test
    void sabatoFerialeDomenicaNo() {
        LocalDate lun = LocalDate.of(2026, 3, 2); // Lunedì
        LocalDate sab = LocalDate.of(2026, 3, 7); // Sabato
        LocalDate dom = LocalDate.of(2026, 3, 8); // Domenica

        assertTrue(Calendario.isFeriale(lun));
        assertTrue(Calendario.isFeriale(sab));
        assertFalse(Calendario.isFeriale(dom));
    }

    @Test
    void prossimiFerialiSaltaDomenica() {
        LocalDate ven = LocalDate.of(2026, 3, 6);
        List<LocalDate> feriali = Calendario.prossimiFeriali(ven, 3);
        assertEquals(List.of(
                LocalDate.of(2026, 3, 7),  // Sabato
                LocalDate.of(2026, 3, 9),  // Lunedì
                LocalDate.of(2026, 3, 10)  // Martedì
        ), feriali);
    }
}
