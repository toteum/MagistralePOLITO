# SP2 - Confronto tra due periodi / due categorie

**Visto in:** 2022-02-02 P1, 2022-02-21 P1, 2023-02-15 P1, 2024-02-19 P1, 2024-09-12 P1, 2026-09-10 P2

## Segnali nella traccia
- "**more** X in 2024 **than** in 2023", "decreased their sales in 2021 with respect to 2019"
- "at least 10K times in 2020 **and** at least 10K times in 2021"
- "installations greater than removals", trimestri del 2022 vs 2021

## Schema
- un solo `filter` sui due periodi, valore = **tupla di contatori** `(1,0)` / `(0,1)`
- `reduceByKey(lambda a, b: (a[0]+b[0], a[1]+b[1]))` e poi `filter(a > b)`
- chi manca in un periodo ha automaticamente 0 in quella componente: niente join

## Errori tipici
- fare due RDD (uno per anno) e un `join`: perde le chiavi assenti in un anno (es. 0 nel 2024) e fa shuffle in piu'
- confronto stretto vs non stretto (P4 nei dati: 6 nel 2023 e 6 nel 2024 non e' "more")
- filtri sulle date: `startswith('2024/')` dipende dal formato della traccia (`/` o `-`)

## File
- `main_rdd.py`: versione RDD commentata (Part 1 + Part 2, con varianti in fondo al file)
- `main_df.py`: stessa logica con i DataFrame (e la query Spark SQL equivalente nei commenti)
- `expected_output.txt`: output atteso sul dataset di prova in `../data/`

Per provarlo: `cd` in questa cartella e `python main_rdd.py` (serve `pyspark`;
cancella `output1/` e `output2/` prima di rieseguire).
