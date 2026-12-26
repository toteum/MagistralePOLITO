# SP5 - Top-K e ordinamento

**Visto in:** 2024-02-05 P1, 2024-06-20 P1, 2026-02-10 P1

## Segnali nella traccia
- "**top 3** countries", "**top-10** Italian users"
- "**sort** the result by this number in descending order"

## Schema
- `top(k, key=...)` o `takeOrdered(k, key=lambda p: -p[1])`: azioni, restituiscono una lista di k elementi
- per salvarli: `sc.parallelize(lista).saveAsTextFile(...)`
- ordinare tutto: `sortBy(lambda p: p[1], ascending=False)` (trasformazione, resta distribuita)

## Errori tipici
- `collect()` + `sorted()` in Python: porta tutto sul driver
- pareggi al k-esimo posto: `top` ne sceglie arbitrariamente; se la traccia li vuole tutti filtra `>= k-esimo`
- `sortByKey` dopo aver messo il valore come chiave e poi dimenticare di riscambiare chiave/valore in output

## File
- `main_rdd.py`: versione RDD commentata (Part 1 + Part 2, con varianti in fondo al file)
- `main_df.py`: stessa logica con i DataFrame (e la query Spark SQL equivalente nei commenti)
- `expected_output.txt`: output atteso sul dataset di prova in `../data/`

Per provarlo: `cd` in questa cartella e `python main_rdd.py` (serve `pyspark`;
cancella `output1/` e `output2/` prima di rieseguire).
