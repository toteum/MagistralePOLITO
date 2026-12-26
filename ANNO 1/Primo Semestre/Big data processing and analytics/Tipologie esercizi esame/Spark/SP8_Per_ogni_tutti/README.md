# SP8 - "Per ogni" / "in tutti" (copertura completa)

**Visto in:** 2022-02-02 P1, 2023-02-15 P1, 2023-09-21 P2

## Segnali nella traccia
- "in **all the twelve months** of the year 2021"
- "watched at least one episode of **each season**"
- "at least 3 trimesters ..." (conteggio dei periodi che soddisfano la condizione)

## Schema
- conto i periodi/elementi **distinti** che soddisfano la condizione per ogni entita'
- numero atteso fisso: `filter(n == 12)`
- numero atteso per gruppo: RDD `(gruppo, totale)` e join sulla coppia `(gruppo, n)` == `(gruppo, totale)`

## Errori tipici
- niente `distinct` -> due acquisti nello stesso mese contano come due mesi
- calcolare il totale atteso sul driver con `collect()` per ogni gruppo invece di un join

## File
- `main_rdd.py`: versione RDD commentata (Part 1 + Part 2, con varianti in fondo al file)
- `main_df.py`: stessa logica con i DataFrame (e la query Spark SQL equivalente nei commenti)
- `expected_output.txt`: output atteso sul dataset di prova in `../data/`

Per provarlo: `cd` in questa cartella e `python main_rdd.py` (serve `pyspark`;
cancella `output1/` e `output2/` prima di rieseguire).
