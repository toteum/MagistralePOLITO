# SP4 - Massimo per gruppo (argmax per gruppo, con pareggi)

**Visto in:** 2024-02-19 P2, 2024-06-20 P2, 2024-09-12 P2, 2025-02-21 P2, 2025-06-12 P2, 2026-06-23 P2

## Segnali nella traccia
- "**for each** category, the item(s) purchased by the **largest** number of users"
- "for each year, the product(s) with the highest annual sales" + "the maximum can differ each year"
- "for each user, the longest TV series ..." / "the most popular job title in each country"

## Schema
- (a) valore per `(gruppo, elemento)`; (b) `reduceByKey(max)` per gruppo; (c) `join` sul gruppo e `filter(v == max)`
- oppure join sulla chiave composta `(gruppo, max)` (Part 2)
- gruppi senza elementi ("NoPurchases"): complemento con `subtract` (vedi SP7)

## Errori tipici
- calcolare **un solo** massimo globale invece di uno per gruppo
- `groupByKey` con gruppi grandi (tutto in memoria)
- `collect()` del massimo per gruppo sul driver: sono tanti valori, resta distribuito (join)

## File
- `main_rdd.py`: versione RDD commentata (Part 1 + Part 2, con varianti in fondo al file)
- `main_df.py`: stessa logica con i DataFrame (e la query Spark SQL equivalente nei commenti)
- `expected_output.txt`: output atteso sul dataset di prova in `../data/`

Per provarlo: `cd` in questa cartella e `python main_rdd.py` (serve `pyspark`;
cancella `output1/` e `output2/` prima di rieseguire).
