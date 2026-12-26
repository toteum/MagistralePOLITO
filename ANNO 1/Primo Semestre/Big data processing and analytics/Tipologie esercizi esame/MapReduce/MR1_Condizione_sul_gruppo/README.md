# MR1 - Condizione sul gruppo (1 job)

**Uscito in:** 2022-02-02, 2022-09-06, 2024-06-20, 2025-02-04, 2025-02-21 (5 appelli su 19)

## Come la riconosci nella traccia
Si selezionano i **gruppi** (citta', aziende, job, paesi, data center...) che soddisfano una condizione
calcolabile guardando **solo le righe di quel gruppo**:

- "**more A than B**", "greater than the number of" (es. Premium > Standard, gratuite > a pagamento, 2021 > 2020)
- "**100%** of", "**all** users", "**no** accepted offers", "**never**"
- "at least N ... **and** no ..." (due contatori nello stesso gruppo)

Il risultato di un gruppo **non dipende dagli altri gruppi** (niente "maximum", niente "the first"):
se compare un massimo/minimo globale -> vai a **MR2**. Se servono due livelli di chiave
(prima per coppia, poi per entita') -> **MR3**.

## Progettazione
| Scelta | Valore |
|---|---|
| Numero di job | **1** |
| Chiave del mapper | il gruppo su cui va verificata la condizione |
| Valore del mapper | l'informazione minima: etichetta (`Text`), `+1/-1`, flag `0/1`, oppure una `Writable` con piu' contatori |
| Filtro nel mapper | si', sulle righe inutili (anni, categorie, paesi...). **Non** filtrare via i controesempi se la condizione e' "tutti/nessuno" |
| Reducer | scorre i valori una volta e aggiorna contatori (memoria O(1)); se la condizione vale -> emit |
| Combiner | solo se i valori sono **sommabili** e il reducer non conta il numero di valori (vedi V3) |

**Risposte alle domande 1.2 / 1.3**
- Job 1: **(c) any number >= 1** - i gruppi sono indipendenti, il reduce si parallelizza
- Job 2: **(a) One single job is needed**

## File
- `src/.../MapperBigData1.java`, `ReducerBigData1.java`: esempio 2025-02-21 (citta' francesi con piu' Premium che Standard)
- `varianti/V1_PiuMenoUno.java`: trucco +1/-1 e conteggio del totale (2022-02-02)
- `varianti/V2_Tutti_o_nessuno.java`: "100% / tutti / nessuno" (2025-02-04)
- `varianti/V3_Writable_contatori.java`: classe Writable con due contatori + combiner (2024-06-20)
- `data/input.txt` -> `data/expected_output.txt` (output atteso, si esegue con il Driver)

## Confronto tra anni (2022-09-06)
Stessa struttura: chiave = CodDC, valore = anno ("2020"/"2021") solo per le righe con kWh > 1000
e anno in {2020, 2021}; il reducer conta i due anni e confronta `count2021 > count2020`.

## Errori tipici (tolgono punti)
- `>` vs `>=` ("greater than" vs "at least"). La soluzione ufficiale del 2022-09-06 usa `>= 1000` ma la traccia dice kWh **greater than** 1000.
- Filtri sulle date fatti con l'anno sbagliato o con confronti tra stringhe di formato diverso (`"2021/..."` vs `"2021-..."`).
- Salvare i valori in una `ArrayList` nel reducer: non serve, e se i valori sono milioni non sta in memoria.
- Condizione "tutti": filtrare nel mapper solo le righe "buone" -> ogni gruppo risulta "tutti buoni".
- Contare il **numero di valori** dopo un combiner (il conteggio e' falsato).
- Soluzione ufficiale 2024-06-20: nel reducer c'e' `sumRejected > 2` invece di `> 10`.
