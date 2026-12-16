# Sistema di Prenotazione Visite Mediche Specialistiche

Progetto per l'insegnamento di **Ingegneria del Software (9 CFU)** — A.A. 2026–2027 (Allievi del III anno in Ingegneria Informatica, Università degli Studi di Brescia).

## Tema e Architettura

Sistema software stand-alone in **Java** sviluppato secondo un processo incrementale/iterativo in **5 versioni** (`v1`..`v5`) per la prenotazione di visite mediche specialistiche nell'ambito di un programma di assistenza sanitaria integrativa.

- **Back-end:** interazione con *configuratore* e *specialista*.
- **Front-end:** interazione con *fruitore*.
- **Tipologie di utente:**
  - **Configuratore:** esponente dell'organizzazione; inserisce, aggiorna e consulta aree territoriali, tipi di visita, piani di assistenza, iscritti, specialisti, prenotazioni, storico e segnalazioni.
  - **Specialista:** medico accreditato; dichiara le disponibilità orarie congrue alla propria specializzazione e consulta le visite prenotate a suo carico.
  - **Fruitore:** iscritto al programma; visualizza i tipi di visita, prenota ed eventualmente cancella visite specialistiche.

## Regole Generali e Validità Annuale

- **Giorni feriali:** lunedì–sabato inclusi (esclusa solo la domenica). Se un fruitore prenota lunedì, la visita deve cadere entro sabato; se prenota martedì, entro il lunedì successivo.
- **Validità annuale:** all'inizio di ogni anno solare i dati dell'anno precedente vengono rimossi dall'esterno (nessuna funzione di reset in-app) spostando/archiviando i file annuali (`./data/<anno>/`).
- **Dati immutabili vs modificabili:** all'inizio dell'anno il configuratore inserisce prima i dati *immutabili* (aree territoriali, tipi di visita, piani di assistenza) e poi i dati *modificabili* (iscritti, specialisti).
- **Piani di assistenza:** ogni iscritto aderisce a un solo piano. Piani distinti hanno un diverso numero massimo di visite prenotabili nell'anno solare (indipendentemente dalla data di iscrizione). Per ogni piano è garantito che la visita avvenga entro i 5 giorni feriali successivi alla prenotazione.
- **Anonimato anagrafico:** l'applicazione gestisce solo codici identificativi univoci per iscritti e specialisti (nessun dato anagrafico, indirizzo, recapito o aspetto fiscale).

---

## Requisiti Funzionali Incrementali

### Versione 1 — Configuratore
- **Accesso:** primo login con credenziali predefinite (`admin`/`admin`), cambio immediato obbligatorio con credenziali personali; `username` globalmente univoco tra configuratori, specialisti e fruitori.
- **Visualizzazione sempre attiva:** in qualsiasi momento (inizializzazione conclusa o meno) il configuratore può visualizzare tutti i dati inseriti.
- **Inizializzazione (bloccante, persistente su più sessioni):**
  - *Step 1 (immutabile):*
    - **Aree territoriali** ($\ge 1$): nome, comuni ($\ge 1$, ciascun comune in una sola area).
    - **Tipi di visita** ($\ge 1$): nome, durata tipica in minuti ($> 0$).
    - **Piani di assistenza** ($\ge 1$): nome, numero massimo di visite/anno ($\ge 1$, distinto per ogni piano).
  - *Step 2 (modificabile):*
    - **Iscritti:** codice univoco, piano, area, numero visite usufruite (inizialmente `0`).
    - **Specialisti:** codice univoco, tipo di visita (1), area (1), sedi ($\ge 1$, in comuni appartenenti all'area dello specialista), disponibilità giornaliera massima in minuti ($\le 480$, ossia 8 ore).
  - *Chiusura inizializzazione:* almeno uno specialista per ogni coppia `(tipo di visita, area territoriale)`. Il sistema guida il configuratore elencando le coppie scoperte e blocca ogni altra operazione (salvo visualizzazione e completamento) finché la copertura non è completa.
- **Modifica (post-inizializzazione):**
  - Aggiunta/cancellazione iscritti (sempre attiva).
  - Aggiunta/cancellazione specialisti e sedi (aggiunte sempre attive; cancellazione bloccata se lascia scoperta una coppia `(tipo, area)` o lascia uno specialista senza sedi).
  - Effetto immediato e non retroattivo (la gestione degli effetti su prenotazioni/accessi è demandata a V2–V3).

### Versione 2 — Specialista
- **Accesso:** primo accesso con codice identificativo unico per impostare credenziali personali (avviso se già registrato); `username` globalmente univoco.
- **Operazioni:**
  - Visualizzazione del proprio tipo di visita e delle proprie sedi.
  - Inserimento disponibilità `(sede, data, intervallo orario)`: al più una per `(sede, data)`; `data` feriale, oltre i 5 giorni feriali successivi alla data corrente, entro 30 giorni solari e non oltre il 31/12; fascia `08:00–19:00`; durata multipla della durata tipica della visita; nessuna sovrapposizione tra sedi nella stessa data; somma durate giornaliere $\le$ disponibilità massima giornaliera.
  - Visualizzazione e modifica delle disponibilità future (oltre i 5 giorni feriali).
  - Visualizzazione delle prenotazioni a proprio carico da oggi (incluso) ai 5 giorni feriali successivi, evidenziando l'intervallo di disponibilità dichiarato (non modificabile).
- **Cancellazione specialista:** accesso consentito in sola lettura alle prenotazioni residue per 5 giorni feriali dalla cancellazione, poi disabilitato.

### Versione 3 — Fruitore
- **Accesso:** primo accesso con codice identificativo unico (come per lo specialista, con avviso se già registrato); `username` globalmente univoco.
- **Autorizzazione:** può prenotare solo se `(visiteUsufruite + prenotazioniAttive) < maxVisiteAnno` del proprio piano.
- **Operazioni:**
  - Visualizzazione tipi di visita.
  - Prenotazione: scelta tipo visita → visualizzazione sedi nella propria area e slot liberi nei 5 giorni feriali successivi → scelta slot → salvataggio `prenotazione attiva`.
  - Disdetta prenotazione attiva fino al giorno di calendario precedente la data della visita (rimozione completa).
  - Passaggio automatico allo storico dal giorno successivo alla visita (senza conferme), salvando fruitore, specialista, tipo visita, sede, data e ora, e incrementando `visiteUsufruite`.
  - Visualizzazione prenotazioni attive e storico annuale.
- **Cancellazione iscritto:** disabilitazione immediata dell'accesso e disdetta automatica delle prenotazioni attive.

### Versione 4 — Configuratore Avanzato ed Eccezioni
- Visualizzazione per il configuratore di: prenotazioni attive, archivio storico visite, disponibilità orarie degli specialisti.
- **Nessuno slot disponibile nei 5 giorni feriali (per fruitore autorizzato):**
  - Messaggio al fruitore (sarà contattato da un operatore).
  - Generazione automatica di una segnalazione per il configuratore.
  - Il configuratore visualizza le segnalazioni e può registrare una prenotazione attiva forzata entro i 5 giorni feriali dalla richiesta con uno specialista della stessa area/tipo, anche fuori dalle disponibilità orarie dichiarate.

### Versione 5 — Importazione Batch
- Importazione in modalità batch (da file JSON/CSV) dei dati di inizializzazione (aree, tipi visita, piani, iscritti, specialisti) nel rispetto dei vincoli V1, mantenendo attiva la modalità interattiva.

---

## Requisiti Non Funzionali e Scelte Tecniche

- **Linguaggio e build:** Java 21, progetti Maven isolati (`v1`..`v5`) con `.jar` eseguibile (`java -ea -jar ...`).
- **Design by Contract:** precondizioni (`@pre`), postcondizioni (`@post`) e invarianti (`@inv`) documentati in Javadoc e verificati a runtime con `assert` (`-ea`).
- **Disaccoppiamento UI:** package `cli` separato da `service` e `domain` per supportare una futura sostituzione con GUI.
- **Persistenza senza DBMS:** file JSON annuali in `./data/<anno>/` tramite Jackson.
- **Tempo:** iniezione di `java.time.Clock` per supportare sia la data di sistema sia la simulazione accelerata in test/demo.

---

## Consegna, Documentazione e Demo

- **Documentazione per ogni versione:** casi d'uso testuali e diagrammi UML (Use Case e Class Diagram) con evidenza delle integrazioni/modifiche rispetto alla versione precedente.
- **Documentazione finale (V5):** diagrammi UML globali puliti (Use Case e Class Diagram) e manuale di installazione e uso.
- **Dati dimostrativi (V5):** almeno 2 configuratori, 3 fruitori, 3 specialisti, 3 tipi di visita, 5 prenotazioni attive e 2 visite nello storico.

---

## Stato Avanzamento

- [x] **Fase 0:** Struttura cartelle, package, formato JSON, interfacce base
- [x] **V1:** Configuratore (`v1/target/visite-v1.jar`, test JUnit 5 `6/6` con `-ea`, PUML e casi d'uso)
- [ ] **V2:** Specialista
- [ ] **V3:** Fruitore
- [ ] **V4:** Configuratore Avanzato ed Eccezioni
- [ ] **V5:** Batch, dati demo, diagrammi globali e manuale
