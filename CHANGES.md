# CHANGES

## Fase 0
- Definita struttura modulare `v1`..`v5`, package (`domain`, `persistence`, `service`, `cli`), formato JSON sotto `./data/<anno>/`, contratti DbC con `assert` e iniezione `Clock`.

## V1 — Configuratore
- Implementato dominio V1 (`Area`, `TipoVisita`, `Piano`, `Sede`, `Iscritto`, `Specialista`, `Utente`, `StatoSistema`, `Calendario`, `DominioException`).
- Implementata persistenza JSON annuale (`ArchivioDati`, `ArchivioJson`) con Jackson + JSR-310.
- Implementati servizi `AuthService` (primo login `admin`/`admin` + cambio obbligatorio) e `ConfigService` (Step 1 immutabile, Step 2 con verifica copertura `(tipo, area)`, modifiche post-inizializzazione).
- Implementata CLI disaccoppiata (`CliApp`, `ConsoleIO`, `Main`).
- Aggiunti test JUnit 5 (`CalendarioTest`, `ConfigServiceTest`) eseguiti con `-ea`.
- Aggiunti `v1/docs/usecase_v1.puml`, `v1/docs/class_v1.puml`, `v1/docs/casi_uso_v1.md`, `v1/docs/DESCRIZIONE_V1.md`.
- Aggiunto `README.md` nella root allineato alla traccia `Elaborato_SE_2026_27.pdf`.
