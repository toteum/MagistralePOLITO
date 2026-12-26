# SP7 - Includere gli assenti (zeri, NONE, mai, complementi)

**Visto in:** 2022-07-04 P2, 2023-02-02 P1-P2, 2023-06-21 P2, 2024-02-05 P2, 2024-02-19 P2, 2025-02-04 P2, 2026-01-27 P2, 2026-02-10 P2

## Segnali nella traccia
- "Save also the information for the countries with **no** cities ... the output line will be **country,0**"
- "The application returns **0** for the tourists who never visited ..."
- "store the pair (NEOID, **"NONE"**)"
- "countries that are **never** associated with ...", "**at most 2** (between 0 and 2)"
- "There are meetings **without** invitations. A meeting without invitations is considered small."

## Schema
- partire dall'**anagrafica** (tutte le chiavi) e fare `leftOuterJoin` + `None -> 0`
- oppure `union` con `(chiave, 0)` + `reduceByKey` (somma)
- anti-join: `subtractByKey` (coppie) o `subtract` (valori)
- "al massimo N, anche 0": complemento di "piu' di N"

## Errori tipici
- partire dall'RDD aggregato: le chiavi con 0 non esistono e spariscono dall'output
- `join` (inner) al posto di `leftOuterJoin`
- non gestire `None` dopo il `leftOuterJoin`
- etichetta sbagliata: la soluzione ufficiale 2024-02-05 scrive "None" ma la traccia chiede "NONE"

## File
- `main_rdd.py`: versione RDD commentata (Part 1 + Part 2, con varianti in fondo al file)
- `main_df.py`: stessa logica con i DataFrame (e la query Spark SQL equivalente nei commenti)
- `expected_output.txt`: output atteso sul dataset di prova in `../data/`

Per provarlo: `cd` in questa cartella e `python main_rdd.py` (serve `pyspark`;
cancella `output1/` e `output2/` prima di rieseguire).
