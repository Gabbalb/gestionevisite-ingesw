package it.unibs.visite.persistence;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.unibs.visite.domain.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementazione JSON su file system sotto {@code <baseDir>/<anno>/}.
 */
public class ArchivioJson implements ArchivioDati {
    private final Path dirAnno;
    private final ObjectMapper mapper;

    public ArchivioJson(Path baseDir, Clock clock) {
        assert baseDir != null && clock != null : "parametri nulli";
        int anno = LocalDate.now(clock).getYear();
        this.dirAnno = baseDir.resolve(String.valueOf(anno));
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public StatoSistema caricaStato() {
        Path file = dirAnno.resolve("stato.json");
        if (!Files.exists(file)) {
            return new StatoSistema(false, false);
        }
        try {
            return mapper.readValue(file.toFile(), StatoSistema.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Errore lettura stato", e);
        }
    }

    @Override
    public void salvaStato(StatoSistema stato) {
        assert stato != null : "stato nullo";
        scriviOggetto("stato.json", stato);
    }

    @Override public List<Utente> caricaUtenti() { return leggiLista("utenti.json", Utente.class); }
    @Override public void salvaUtenti(List<Utente> utenti) { scriviOggetto("utenti.json", utenti); }

    @Override public List<Area> caricaAree() { return leggiLista("aree.json", Area.class); }
    @Override public void salvaAree(List<Area> aree) { scriviOggetto("aree.json", aree); }

    @Override public List<TipoVisita> caricaTipiVisita() { return leggiLista("tipi_visita.json", TipoVisita.class); }
    @Override public void salvaTipiVisita(List<TipoVisita> tipi) { scriviOggetto("tipi_visita.json", tipi); }

    @Override public List<Piano> caricaPiani() { return leggiLista("piani.json", Piano.class); }
    @Override public void salvaPiani(List<Piano> piani) { scriviOggetto("piani.json", piani); }

    @Override public List<Iscritto> caricaIscritti() { return leggiLista("iscritti.json", Iscritto.class); }
    @Override public void salvaIscritti(List<Iscritto> iscritti) { scriviOggetto("iscritti.json", iscritti); }

    @Override public List<Specialista> caricaSpecialisti() { return leggiLista("specialisti.json", Specialista.class); }
    @Override public void salvaSpecialisti(List<Specialista> specialisti) { scriviOggetto("specialisti.json", specialisti); }

    private <T> List<T> leggiLista(String nomeFile, Class<T> tipo) {
        Path file = dirAnno.resolve(nomeFile);
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, tipo);
            return mapper.readValue(file.toFile(), listType);
        } catch (IOException e) {
            throw new UncheckedIOException("Errore lettura " + nomeFile, e);
        }
    }

    private void scriviOggetto(String nomeFile, Object valore) {
        assert valore != null : "valore nullo";
        try {
            Files.createDirectories(dirAnno);
            mapper.writeValue(dirAnno.resolve(nomeFile).toFile(), valore);
        } catch (IOException e) {
            throw new UncheckedIOException("Errore scrittura " + nomeFile, e);
        }
    }
}
