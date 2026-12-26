# SP3 - Confronto con un valore globale (massimo con pareggi, media, %)

**Visto in:** 2022-02-02 P2, 2022-09-06 P1-P2, 2024-02-05 P1, 2024-02-19 P1, 2026-01-27 P1, 2026-06-23 P1

## Segnali nella traccia
- "the X with the **maximum** number of ..." + "**All** the apps associated with the maximum ..."
- "dimension exceeding the **average** dimension considering all ..."
- "at least **90% of** the data centers"

## Schema
- valori per chiave -> `cache()` -> **un'azione** che produce un numero (`max()`, `mean()`, `count()`)
- `filter(v == massimo)` (tiene tutti i pari merito) o `filter(v > media)`
- il numero sul driver va bene (e' uno solo); non va bene fare `collect()` di tutto l'RDD

## Errori tipici
- `top(1)` / `take(1)` dopo un ordinamento: perde i pari merito
- percentuali con `int()`: `int(0.9 * N)` tronca (soluzione ufficiale 2022-09-06); confronta con il float
- dimenticare `cache()` sull'RDD usato sia per il massimo sia per il filtro (viene ricalcolato)

## File
- `main_rdd.py`: versione RDD commentata (Part 1 + Part 2, con varianti in fondo al file)
- `main_df.py`: stessa logica con i DataFrame (e la query Spark SQL equivalente nei commenti)
- `expected_output.txt`: output atteso sul dataset di prova in `../data/`

Per provarlo: `cd` in questa cartella e `python main_rdd.py` (serve `pyspark`;
cancella `output1/` e `output2/` prima di rieseguire).
