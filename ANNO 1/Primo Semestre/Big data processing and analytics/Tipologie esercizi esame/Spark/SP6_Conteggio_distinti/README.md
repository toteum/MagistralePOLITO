# SP6 - Conteggio di distinti

**Visto in:** 2022-02-21 P2, 2022-07-04 P2, 2023-09-21 P2, 2024-02-05 P2, 2025-02-04 P2, 2026-01-27 P2, 2026-06-23 P1, 2026-09-10 P2

## Segnali nella traccia
- "number of **distinct** customers", "**different** products", "**unique** observatories"
- "Pay attention that the same user can perform the same action ... **multiple times**"
- "number of distinct 2025 flights for which that passenger holds at least one ticket"

## Schema
- `map` alla coppia `(chiave, elemento)` -> `distinct()` -> `(chiave, 1)` -> `reduceByKey`
- DataFrame: `countDistinct`

## Errori tipici
- contare righe al posto dei distinti (l'errore piu' frequente: "conteggio di duplicati")
- `distinct()` sulla riga intera invece che sulla coppia che interessa
- `groupByKey().mapValues(lambda v: len(set(v)))`: funziona ma porta ogni gruppo in memoria

## File
- `main_rdd.py`: versione RDD commentata (Part 1 + Part 2, con varianti in fondo al file)
- `main_df.py`: stessa logica con i DataFrame (e la query Spark SQL equivalente nei commenti)
- `expected_output.txt`: output atteso sul dataset di prova in `../data/`

Per provarlo: `cd` in questa cartella e `python main_rdd.py` (serve `pyspark`;
cancella `output1/` e `output2/` prima di rieseguire).
