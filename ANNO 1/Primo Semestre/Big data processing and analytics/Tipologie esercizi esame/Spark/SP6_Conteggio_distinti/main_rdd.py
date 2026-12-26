# SP6 - CONTEGGIO DI DISTINTI  (versione RDD)
# "distinct customers", "different products", "unique observatories", "the same user can ... multiple times"
# Schema: map alla COPPIA (chiave, elemento) -> distinct() -> (chiave, 1) -> reduceByKey
# Visto in: 2022-02-21 P2, 2022-07-04 P2, 2023-09-21 P2, 2024-02-05 P2, 2025-02-04 P2,
#           2026-01-27 P2, 2026-06-23 P1, 2026-09-10 P2
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

purchases_rdd = sc.textFile('../data/Purchases.txt')   # Timestamp,CID,PID,Price
output_path1 = 'output1'
output_path2 = 'output2'

# ---------------------------------------------------------------------------
# Part 1 - Numero di prodotti DIVERSI acquistati da ogni cliente nel 2024. Output: CID,n
# ---------------------------------------------------------------------------
res1 = purchases_rdd \
    .filter(lambda line: line.startswith('2024/')) \
    .map(lambda line: (line.split(',')[1], line.split(',')[2])) \
    .distinct() \
    .map(lambda p: (p[0], 1)) \
    .reduceByKey(lambda a, b: a + b)
# ERRORE TIPICO: contare le righe senza distinct -> chi compra 3 volte lo stesso prodotto conta 3.
res1.map(lambda p: p[0] + ',' + str(p[1])).saveAsTextFile(output_path1)

# ---------------------------------------------------------------------------
# Part 2 - Prodotti acquistati da almeno 4 clienti DIVERSI (tutti gli anni). Output: PID,n
# ---------------------------------------------------------------------------
res2 = purchases_rdd \
    .map(lambda line: (line.split(',')[2], line.split(',')[1])) \
    .distinct() \
    .mapValues(lambda v: 1) \
    .reduceByKey(lambda a, b: a + b) \
    .filter(lambda p: p[1] >= 4)
res2.map(lambda p: p[0] + ',' + str(p[1])).saveAsTextFile(output_path2)

# VARIANTI
# - distinti + totale nello stesso passaggio (2026-09-10: biglietti E voli distinti per passeggero):
#   calcolare i due RDD separatamente ((PID,1) e (PID,FID).distinct()) e poi join per chiave.
# - mesi distinti con almeno un evento (2022-07-04 P2): coppie (server, mese).distinct() e poi conta;
#   "mesi SENZA eventi" = 12 - mesi con eventi (+ server mai presenti -> 12, vedi SP7).
# - meno di 2 partecipanti DISTINTI (2025-02-04 P2): conta distinti, filtra >= 2 e poi
#   subtractByKey per tenere quelli con 0 o 1 (vedi SP7).
