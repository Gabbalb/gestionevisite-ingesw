# HANDOFF

## Stato attuale
- **Completato:** Fase 0, V1 (codice, DbC, test JUnit 5, `.puml`, casi d'uso, build `.jar`).
- **Prossimo step:** Fase 2 — V2 (Specialista):
  - Accesso primo login specialista con codice univoco per impostare credenziali.
  - Gestione disponibilità `(sede, data, inizio, fine)` con vincoli temporali (`Clock`, feriali lun-sab, >5gg feriali, <=30gg solari, <=31/12, 08:00-19:00, multiplo durata, no sovrapposizioni, somma <= maxMinutiGiorno).
  - Visualizzazione/modifica disponibilità future e prenotazioni a carico (0..5gg feriali).
  - Cancellazione specialista: lettura prenotazioni residue per 5 giorni feriali, poi disabilitazione.
  - Aggiornamento `.puml` con diff (`#LightGreen`, `#LightYellow`).
