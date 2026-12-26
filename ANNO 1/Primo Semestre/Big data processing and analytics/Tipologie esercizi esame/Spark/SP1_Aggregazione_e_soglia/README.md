# SP1 - Aggregazione per chiave + soglia

**Visto in:** 2022-07-04 P1, 2023-02-02 P2, 2025-02-04 P1, 2025-02-21 P1, 2025-06-12 P1, 2026-02-10 P2

## Segnali nella traccia
- "selects the X with **at least / more than N** ..."
- "compute for each X the number / sum of ..."
- filtro tramite un altro file: "considering only **Italian** users", "**Business** plan", "**comedy** series" -> semi-join
- due livelli: "users who are superstars of **at least 20 POIs**" (prima per coppia, poi per entita')

## Schema
- `filter` (anno/tipo) -> `map` a `(chiave, 1)` o `(chiave, valore)` -> `reduceByKey` -> `filter` sulla soglia
- filtro su un altro file: `join` con un RDD `(chiave, None)` gia' filtrato (semi-join)
- due livelli: chiave `(A, B)` -> `reduceByKey` -> `filter` -> chiave `A` -> `reduceByKey` -> `filter`

## Errori tipici
- `>` vs `>=` (2023-02-02: "at least 500" ma la soluzione ufficiale usa `> 500`)
- `groupByKey` per contare: usa `reduceByKey` (pre-aggregazione locale, meno shuffle)
- join tra due file grandi quando basta filtrare prima uno dei due (filtra SEMPRE prima del join)
- RDD riusato due volte senza `cache()`

## File
- `main_rdd.py`: versione RDD commentata (Part 1 + Part 2, con varianti in fondo al file)
- `main_df.py`: stessa logica con i DataFrame (e la query Spark SQL equivalente nei commenti)
- `expected_output.txt`: output atteso sul dataset di prova in `../data/`

Per provarlo: `cd` in questa cartella e `python main_rdd.py` (serve `pyspark`;
cancella `output1/` e `output2/` prima di rieseguire).
