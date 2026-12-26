# SP9 - Statistiche multiple e classificazione in fasce

**Visto in:** 2022-09-06 P2, 2023-06-21 P1-P2, 2023-09-21 P1, 2024-06-20 P1, 2026-09-10 P1

## Segnali nella traccia
- "compute (i) the **average**, (ii) the **maximum**, (iii) the **minimum** duration"
- "the number of **large, medium, and small** meetings" (fasce)
- "number of tickets **and** average fare"

## Schema
- un solo `reduceByKey` con tupla `(count, sum, max, min)` e media `sum / count` alla fine
- fasce: funzione che restituisce `(1,0,0)`, `(0,1,0)`, `(0,0,1)` e somma componente per componente
- media di un conteggio (2023-09-21 P1): prima conta per (serie, stagione), poi tupla `(somma, 1)` per serie

## Errori tipici
- media delle medie, oppure `reduceByKey(lambda a, b: (a + b) / 2)` (sbagliato!)
- confini delle fasce: "between 20 and 5" include 5 e 20
- dimenticare le entita' con 0 (meeting senza inviti -> "small", vedi SP7)

## File
- `main_rdd.py`: versione RDD commentata (Part 1 + Part 2, con varianti in fondo al file)
- `main_df.py`: stessa logica con i DataFrame (e la query Spark SQL equivalente nei commenti)
- `expected_output.txt`: output atteso sul dataset di prova in `../data/`

Per provarlo: `cd` in questa cartella e `python main_rdd.py` (serve `pyspark`;
cancella `output1/` e `output2/` prima di rieseguire).
