# Descrizione tecnica V1

## Entry point
### `Main.java`
- `main(String[] args)`: istanzia `Clock.systemDefaultZone()`, `ArchivioJson` su `./data/<anno>/`, `AuthService`, `ConfigService`, `ConsoleIO` su `System.in`/`System.out`, e avvia `CliApp.avvia()`.

---

## Package `domain`

### `DominioException.java`
- Estende `RuntimeException`. Segnala violazioni di regole di business o input utente non validi (separata dagli `assert` DbC usati per errori di contratto/invarianti interni).

### `Calendario.java`
- `isFeriale(LocalDate data)`: ritorna `true` da lunedì a sabato, `false` solo la domenica (`DayOfWeek.SUNDAY`).
- `prossimiFeriali(LocalDate da, int quanti)`: restituisce i primi `quanti` giorni feriali strettamente successivi a `da`, saltando le domeniche.
- `aggiungiFeriali(LocalDate da, int n)`: restituisce l'n-esimo giorno feriale successivo a `da` (`n >= 1`).

### `Ruolo.java`
- Enum dei ruoli di sistema: `CONFIGURATORE`, `SPECIALISTA`, `FRUITORE`.

### `Utente.java`
- Rappresenta credenziali e stato di accesso (`username`, `password`, `ruolo`, `codice`, `primoAccesso`, `attivo`, `cancellatoIl`).
- Costruttore `Utente(username, password, ruolo, codice, primoAccesso)`: normalizza `username` (`trim()`), imposta `attivo = true` e verifica le invarianti con `checkInvarianti()`.
- `checkInvarianti()`: asserisce `username` non vuoto, `password` non vuota, `ruolo != null`.
- Getter/setter standard (necessari a Jackson); `setUsername` e `setPassword` asseriscono valori non vuoti.

### `StatoSistema.java`
- Traccia `step1Completato` e `inizializzato` con invariante `!inizializzato || step1Completato`.

### `Area.java` (`record`)
- `Area(String nome, List<String> comuni)`: normalizza `nome` e `comuni` (trim + distinct), asserisce `nome` non vuoto e `comuni` non vuoti.
- `contieneComune(String comune)`: verifica (case-insensitive) se il comune appartiene all'area.

### `TipoVisita.java` (`record`)
- `TipoVisita(String nome, int durataMinuti)`: normalizza `nome`, asserisce `nome` non vuoto e `durataMinuti > 0`.

### `Piano.java` (`record`)
- `Piano(String nome, int maxVisiteAnno)`: normalizza `nome`, asserisce `nome` non vuoto e `maxVisiteAnno >= 1`.

### `Sede.java` (`record`)
- `Sede(String nome, String comune)`: normalizza entrambi i campi e asserisce non siano vuoti.

### `CoppiaTipoArea.java` (`record`)
- Coppia `(tipoVisita, area)` usata per segnalare le combinazioni ancora prive di copertura specialistica.

### `Iscritto.java`
- Rappresenta un fruitore (`codice`, `piano`, `area`, `visiteUsufruite`, `attivo`).
- Costruttore `Iscritto(codice, piano, area)`: inizializza `visiteUsufruite = 0`, `attivo = true`, verifica `checkInvarianti()`.
- `setVisiteUsufruite(int)`: aggiorna il contatore e verifica `visiteUsufruite >= 0`.

### `Specialista.java`
- Rappresenta uno specialista (`codice`, `tipoVisita`, `area`, `sedi`, `maxMinutiGiorno`, `attivo`, `cancellatoIl`), con costante `MAX_MINUTI_GIORNO = 480`.
- Costruttore `Specialista(...)`: copia `sedi`, imposta `attivo = true`, verifica invarianti (`sedi` non vuote, `1 <= maxMinutiGiorno <= 480`).
- `aggiungiSede(Sede)`: aggiunge la sede se non già presente per nome (case-insensitive), altrimenti lancia `DominioException`.
- `rimuoviSede(String nomeSede)`: blocca con `DominioException` se `sedi.size() <= 1` o se la sede non esiste.

---

## Package `persistence`

### `ArchivioDati.java`
- Interfaccia repository per lettura/scrittura di `StatoSistema`, `Utente`, `Area`, `TipoVisita`, `Piano`, `Iscritto`, `Specialista`.

### `ArchivioJson.java`
- Implementa `ArchivioDati` su `./data/<anno>/` usando Jackson `ObjectMapper` con `JavaTimeModule` (date ISO leggibili).
- `ArchivioJson(Path baseDir, Clock clock)`: risolve la directory annuale `baseDir/<anno>`.
- `caricaStato()` / `salvaStato(StatoSistema)`: legge/scrive `stato.json` (se assente ritorna `(false, false)`).
- `carica*()` / `salva*(...)`: delegano ai metodi privati `leggiLista(file, tipo)` (ritorna lista vuota se il file non esiste) e `scriviOggetto(file, valore)` (crea le directory se mancanti e serializza in JSON indentato).

---

## Package `service`

### `AuthService.java`
- `AuthService(ArchivioDati)`: al costruttore chiama `inizializzaAdminSeAssente()`, creando `admin`/`admin` (`CONFIGURATORE`, `primoAccesso = true`) se in `utenti.json` non ci sono configuratori.
- `login(username, password)`: cerca utente con credenziali corrispondenti; lancia `DominioException` se errate o se `!attivo`.
- `cambiaCredenzialiPrimoAccesso(usernameAttuale, nuovoUsername, nuovaPassword)`: rifiuta `admin`, stringhe vuote o username già occupato (globalmente, case-insensitive); aggiorna credenziali e imposta `primoAccesso = false`.
- `aggiungiConfiguratore(username, password)`: crea un nuovo utente `CONFIGURATORE` verificando l'unicità globale dello username.

### `ConfigService.java`
- `getClock()`, `getStato()`: espongono `Clock` e `StatoSistema`.
- **Step 1** (bloccato da `richiediStep1Aperto()` se `step1Completato == true`):
  - `aggiungiArea(nome, comuni)`: verifica unicità nome area e che nessun comune appartenga già a un'altra area.
  - `aggiungiTipoVisita(nome, durataMinuti)`: verifica unicità nome e `durataMinuti > 0`.
  - `aggiungiPiano(nome, maxVisiteAnno)`: verifica unicità nome e che `maxVisiteAnno >= 1` sia distinto da tutti gli altri piani.
  - `chiudiStep1()`: richiede almeno 1 area, 1 tipo visita e 1 piano; imposta `step1Completato = true`.
- **Step 2 e post-inizializzazione** (richiedono `step1Completato == true`):
  - `aggiungiIscritto(codice, nomePiano, nomeArea)`: verifica codice univoco (tra iscritti e specialisti) ed esistenza di piano e area.
  - `cancellaIscritto(codice)`: richiede `inizializzato == true`; rimuove l'iscritto per codice.
  - `aggiungiSpecialista(codice, nomeTipoVisita, nomeArea, sedi, maxMinutiGiorno)`: verifica codice univoco, `1 <= maxMinutiGiorno <= 480`, almeno 1 sede e che ogni sede sia in un comune dell'area assegnata.
  - `cancellaSpecialista(codice)`: richiede `inizializzato == true`; blocca la cancellazione se lo specialista è l'unico attivo per `(tipoVisita, area)`.
  - `aggiungiSedeSpecialista(codiceSpecialista, sede)`: verifica che il comune della sede appartenga all'area dello specialista e la aggiunge.
  - `rimuoviSedeSpecialista(codiceSpecialista, nomeSede)`: richiede `inizializzato == true`; delega a `Specialista.rimuoviSede` (blocca se ultima sede).
  - `coppieMancanti()`: calcola il prodotto cartesiano `TipiVisita x Aree` filtrando le coppie senza specialisti attivi.
  - `chiudiInizializzazione()`: se `coppieMancanti()` è vuoto imposta `inizializzato = true`, altrimenti lancia `DominioException` elencando le coppie scoperte.
- **Visualizzazione** (sempre attiva): `elencaAree()`, `elencaTipiVisita()`, `elencaPiani()`, `elencaIscritti()`, `elencaSpecialisti()` restituiscono copie immutabili.

---

## Package `cli`

### `ConsoleIO.java`
- Wrapper minimale su `Scanner` e `PrintStream`: `println`, `leggiTesto`, `leggiIntero` (ripete su input non numerico), `leggiLista` (divide su `,` e rimuove vuoti).

### `CliApp.java`
- `avvia()`: loop principale `[1] Login / [0] Esci`.
- `eseguiLogin()`: autentica tramite `AuthService`, gestisce il cambio credenziali obbligatorio al primo accesso, poi apre `menuConfiguratore()`.
- `menuConfiguratore()`: instrada dinamicamente tra `menuStep1()`, `menuStep2Init()` (mostrando le coppie mancanti) e `menuPostInit()` in base a `StatoSistema`.
- `aggiungiIscrittoCli()`, `aggiungiSpecialistaCli()`, `aggiungiSedeCli()`, `stampaTuttiIDati()`: raccolgono input da `ConsoleIO` e invocano `ConfigService`, catturando `DominioException` per mostrare i messaggi senza interrompere la sessione.

---

## Test (`src/test/java/it/unibs/visite/`)

### `CalendarioTest.java`
- `sabatoFerialeDomenicaNo()`: verifica che lunedì e sabato siano feriali e la domenica no.
- `prossimiFerialiSaltaDomenica()`: verifica il salto della domenica nel calcolo dei prossimi N feriali.

### `ConfigServiceTest.java`
- `primoLoginAdminECambioCredenziali()`: verifica accesso `admin`/`admin`, rifiuto cambio con `admin`, aggiornamento credenziali.
- `vincoliStep1EImmutabilita()`: verifica blocco comune duplicato, `maxVisiteAnno` duplicato, chiusura incompleta e immutabilità dopo chiusura Step 1.
- `coperturaStep2EPersistenzaTraSessioni()`: verifica sedi fuori area, limite 480 minuti, blocco chiusura su coppie mancanti e persistenza su nuova istanza `ArchivioJson`.
- `cancellazioniPostInizializzazioneBloccateSeViolanoVincoli()`: verifica blocco cancellazione unico specialista e ultima sede, e sblocco quando esistono alternative.
