# MR2 - Massimo (o minimo) globale (2 job)

**Uscito in:** 2022-02-21, 2022-07-04, 2023-02-02, 2023-06-21, 2024-02-05, 2024-09-12, 2026-06-23
(7 appelli su 19: e' la tipologia MapReduce piu' frequente)

## Come la riconosci nella traccia
- "the **X with the highest / maximum / largest** number of ..."
- "If more than one ... the **first / last in alphabetical order** is selected" (tie-break)
- "the first year with the maximum ...", "Categories with the largest number of products" (tutti i pari merito)
- Output di **una sola riga** (o poche, se si tengono i pari merito)

Il massimo e' **globale**: per sapere chi vince bisogna confrontare tutti i gruppi -> serve un punto
in cui un **solo reducer** vede tutti i candidati.

## Progettazione
| | Job 1 | Job 2 |
|---|---|---|
| Mapper | filtro + `(chiave, 1)` | `(NullWritable, "chiave,conteggio")` |
| Reducer | somma per chiave + **massimo locale** (attributi + `cleanup`) | **massimo globale** con lo stesso tie-break |
| N. reducer | **any >= 1** | **exactly 1** |
| Input | file della traccia (`TextInputFormat`) | output job 1 (`KeyValueTextInputFormat`: `Text, Text`) |

**Risposte alle domande 1.2 / 1.3**: Job 1 -> **(c) any number >= 1**; Job 2 -> **(c) exactly 1**.

Perche' non un job solo con 1 reducer? Funziona, ma tutto il conteggio finisce su un reducer:
non e' scalabile. Le soluzioni ufficiali usano sempre i due job.

Combiner: nel job 1 si puo' aggiungere un combiner che **somma** (classe a parte, NON `ReducerBigData1`,
che emette solo in `cleanup`).

Alternativa (soluzione 2024-09-12): il massimo locale si puo' calcolare anche nel **Mapper 2**
(attributi + `cleanup`), lasciando il Reducer 1 come semplice somma.

## Tie-break (copia la riga giusta)
| Traccia | Condizione di aggiornamento |
|---|---|
| first in alphabetical order | `count > best \|\| (count == best && key.compareTo(bestKey) < 0)` |
| last in alphabetical order (es. "last MID", 2023-06-21) | `count > best \|\| (count == best && key.compareTo(bestKey) > 0)` |
| first year (chiave numerica, 2022-02-21) | `count > best \|\| (count == best && year < bestYear)` |
| tutti i pari merito (2024-09-12) | lista: `>` svuota e aggiunge, `==` aggiunge (`varianti/V1`) |
| minimo invece di massimo | inizializza `best = Integer.MAX_VALUE` e usa `<` |

## File
- `src/...`: esempio 2023-02-02 (citta' con piu' case < 60 mq; a parita' la prima alfabetica)
- `varianti/V1_Tutti_i_pareggi.java`: tutte le chiavi con il massimo (2024-09-12)
- `varianti/V2_Condizione_poi_massimo.java`: filtro sul gruppo e poi massimo (2026-06-23)
- `data/input.txt` -> `data/expected_output.txt` (Torino, Milano e Bari hanno 2 case piccole: vince Bari)

Al posto della stringa `"chiave,conteggio"` si puo' usare una classe `Writable` (soluzioni 2023-02-02
e 2026-06-23): all'esame va dichiarata (nome, attributi, `toString`).

## Errori tipici
- Inizializzare `best` a 0 e poi aggiornare solo con `>`: se tutti i conteggi sono 0 non si sceglie nessuno.
- Tie-break diverso tra Reducer 1 e Reducer 2.
- Dimenticare il controllo `bestKey != null` in `cleanup` (un reducer puo' non ricevere chiavi).
- Rispondere "any number" per il job 2: con la chiave unica serve **exactly 1**.
- Soluzione ufficiale 2023-02-02: nel driver il job 2 ha `setNumReduceTasks(0)`, quindi il Reducer 2
  non viene eseguito e l'output contiene tutte le citta'. Deve essere 1.
