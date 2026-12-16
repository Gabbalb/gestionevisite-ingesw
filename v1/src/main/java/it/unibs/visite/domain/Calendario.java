package it.unibs.visite.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Regole di calendario: giorni feriali da lunedì a sabato (esclusa solo la domenica).
 */
public final class Calendario {
    private Calendario() {}

    /**
     * @pre data != null
     * @post result == (data.getDayOfWeek() != DayOfWeek.SUNDAY)
     */
    public static boolean isFeriale(LocalDate data) {
        assert data != null : "data nulla";
        return data.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    /**
     * Restituisce i primi {@code quanti} giorni feriali strettamente successivi a {@code da}.
     *
     * @pre da != null && quanti >= 0
     * @post result.size() == quanti && result.stream().allMatch(Calendario::isFeriale)
     */
    public static List<LocalDate> prossimiFeriali(LocalDate da, int quanti) {
        assert da != null && quanti >= 0 : "parametri non validi";
        List<LocalDate> result = new ArrayList<>(quanti);
        LocalDate d = da.plusDays(1);
        while (result.size() < quanti) {
            if (isFeriale(d)) {
                result.add(d);
            }
            d = d.plusDays(1);
        }
        assert result.size() == quanti;
        return result;
    }

    /**
     * Restituisce l'n-esimo giorno feriale successivo a {@code da} (n >= 1).
     *
     * @pre da != null && n >= 1
     * @post isFeriale(result)
     */
    public static LocalDate aggiungiFeriali(LocalDate da, int n) {
        assert da != null && n >= 1 : "parametri non validi";
        List<LocalDate> lista = prossimiFeriali(da, n);
        return lista.getLast();
    }
}
