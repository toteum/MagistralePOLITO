# MR4 - Insieme piccolo in memoria nel reducer (1 job)

**Uscito in:** 2025-06-12, 2026-01-27, 2026-09-10 (3 appelli su 19, tutti recenti)

## Come la riconosci nella traccia
Per ogni gruppo serve sapere **quali valori distinti** compaiono (o quante volte compare ciascuno),
e la traccia dice esplicitamente che i valori distinti sono **pochi**:

- "the number of distinct values ... is **seven**, i.e., it is a small value"
- "the total number of distinct categories is 1000 (that value **can be considered small**)"
- "the distinct airlines of one destination airport **can** [be stored] ... at most 500"
- richieste: "**most frequent** X for each group", "at most 2 categories", "number of **distinct** airlines"

E' la stessa frase che, al contrario ("cannot be stored in a Java variable"), ti manda a **MR3**.
Leggi bene **cosa** sta in memoria: i valori distinti si' (HashSet/HashMap), le righe del gruppo no
(si contano con un contatore).

## Progettazione
| Scelta | Valore |
|---|---|
| Numero di job | **1** |
| Mapper | filtro + `(gruppo, valore)` |
| Reducer | contatore delle righe + `HashSet` (distinti) o `HashMap<valore, conteggio>` (frequenze), **creati dentro `reduce()`** |
| N. reducer | **any >= 1** |
| Combiner | di solito **no** (vedi V2) |

**Risposte alle domande 1.2 / 1.3**: Job 1 -> **(c) any number >= 1**; Job 2 -> **(a) One single job is needed**.

## File
- `src/...`: esempio 2026-01-27 (paesi con piu' di N POI e al massimo 2 categorie; N ridotto a 3 per il test)
- `varianti/V1_Frequenze_HashMap.java`: valore piu' frequente per gruppo, tie-break alfabetico (2025-06-12)
- `varianti/V2_Distinti_e_soglia.java`: soglia sul numero di righe + numero di distinti (2026-09-10)
- `data/input.txt` -> `data/expected_output.txt` (France: 4 POI, 2 categorie)

## Alternativa senza strutture dati (soluzione ufficiale 2026-01-27)
Per "al massimo 2 categorie" bastano due variabili `category1`, `category2`: alla terza categoria
diversa il gruppo e' escluso (si puo' fare `return`). Va bene, ma l'HashSet e' piu' facile da
adattare (es. "at most 5 categories").

## Errori tipici
- Dichiarare l'`HashSet` come attributo della classe senza svuotarlo: i valori si accumulano tra gruppi diversi.
- Salvare in memoria **le righe** (es. i voli) invece dei soli valori distinti.
- Usare un combiner che rimuove i duplicati quando il reducer deve anche contare le righe.
