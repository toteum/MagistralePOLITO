# MR3 - Due livelli di aggregazione (2 job)

**Uscito in:** 2023-02-15, 2023-09-21, 2024-02-19, 2026-02-10 (4 appelli su 19)

## Come la riconosci nella traccia
La condizione finale riguarda un'entita' (utente, serie, paese) ma si calcola contando
**sottogruppi** di quell'entita' (POI, stagioni, citta', item):

- "users for whom there are **at least 10 distinct POIs** where the user made **at least 500** check-ins"
- "at least 50 **distinct** items" + "the list ... **cannot be stored in a Java variable**"
- "**average** number of houses **per city** in each country"
- "number of **long and short seasons**" (una stagione e' lunga se ha > 10 episodi)

Segnale decisivo: compaiono **due chiavi annidate** (coppia -> entita') oppure "distinct" su un
insieme **grande**. Se invece la traccia dice che i valori distinti sono **pochi** ("small",
"can be stored", "at most 500") -> **MR4** (un job solo, insieme in memoria).

## Progettazione
| | Job 1 | Job 2 |
|---|---|---|
| Chiave | la **coppia** (`"utente,POI"`, `"citta',paese"`, `"serie,stagione"`) | l'**entita'** (utente, paese, serie) |
| Reducer | aggrega la coppia, applica la soglia 1, emette `(entita', valore)` | aggrega l'entita', applica la soglia 2 |
| N. reducer | **any >= 1** | **any >= 1** |
| Combiner | si' se il valore e' sommabile (vedi Driver) | dipende (no per la media) |

**Risposte alle domande 1.2 / 1.3**: Job 1 -> **(c) any number >= 1**; Job 2 -> **(d) any number >= 1**.

Trucco per i **distinti**: mettere la coppia nella chiave con valore `NullWritable`. Lo shuffle
raggruppa i duplicati, quindi ogni coppia distinta arriva **una volta** a `reduce()`.

## File
- `src/...`: esempio 2026-02-10 (soglie ridotte a 3 e 2 per il file di prova; nella traccia 500 e 10)
- `varianti/V1_Conteggio_distinti.java`: distinti che non stanno in memoria (2024-02-19)
- `varianti/V2_Media_per_gruppo.java`: media per gruppo (2023-02-15)
- `varianti/V3_Classificazione.java`: classifico il risultato del livello 1 (2023-09-21)
- `data/input.txt` -> `data/expected_output.txt` (U1 e U3)

## Errori tipici
- Usare un `HashSet` nel reducer quando la traccia dice che la lista **non** sta in memoria.
- Chiave "citta'" da sola quando la stessa citta' puo' esistere in paesi diversi: usare `"citta',paese"`.
- Divisione intera nella media: `(double) sum / n`.
- Soluzione ufficiale 2024-02-19: filtro `<= "2023/12/21"` invece di `"2023/12/31"`.
- Soluzione ufficiale 2026-02-10: i tipi dichiarati non coincidono con quelli scritti
  (Mapper 2 dichiara `Text` ma scrive `IntWritable`; Reducer 1 dichiara `NullWritable` ma scrive
  `IntWritable`): cosi' non compila. Controlla sempre che i tipi generici coincidano con le `write`.
