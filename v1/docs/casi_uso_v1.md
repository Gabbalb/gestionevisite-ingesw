# Casi d'uso V1 — Configuratore

- **UC1 — Primo accesso Configuratore:** Login con `admin`/`admin`; cambio obbligatorio con username personale univoco (non `admin`) e password.
- **UC2 — Inizializzazione Step 1 (immutabile):** Inserimento aree (comuni disgiunti), tipi di visita (durata > 0), piani (max visite/anno distinto). Chiusura Step 1 con almeno 1 elemento per categoria.
- **UC3 — Inizializzazione Step 2:** Inserimento iscritti (codice univoco, piano, area) e specialisti (codice, tipo, area, >= 1 sede in comune dell'area, max minuti <= 480).
- **UC4 — Chiusura inizializzazione:** Verifica copertura di ogni coppia `(tipoVisita, area)`; elenca le coppie mancanti e blocca fino al completamento.
- **UC5 — Modifica post-inizializzazione:** Aggiunta/cancellazione iscritti; aggiunta/cancellazione specialisti e sedi (bloccata se viola copertura `(tipo, area)` o lascia 0 sedi).
- **UC6 — Visualizzazione dati:** Consultazione di aree, tipi visita, piani, iscritti e specialisti (sempre attiva).
