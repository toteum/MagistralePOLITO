# SP7 - INCLUDERE GLI ASSENTI (zeri, "NONE", "NoPurchases", "mai", complementi)  (versione RDD)
# Le aggregazioni producono solo le chiavi che COMPAIONO nei dati. Se la traccia vuole anche
# quelle che non compaiono ("Save also ... with 0", "store CodT,0", "NONE", "never"), il punto
# di partenza deve essere il file ANAGRAFICO (tutti i clienti / server / paesi).
# Visto in: 2022-07-04 P2, 2023-02-02 P1-P2, 2023-06-21 P2, 2024-02-05 P2, 2024-02-19 P2,
#           2025-02-04 P2, 2026-01-27 P2, 2026-02-10 P2 (e i complementi in 2022-02-21 P2, 2023-02-15 P2)
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

customers_rdd = sc.textFile('../data/Customers.txt')   # CID,Name,Surname,City,Country
purchases_rdd = sc.textFile('../data/Purchases.txt')   # Timestamp,CID,PID,Price
output_path1 = 'output1'
output_path2 = 'output2'

allCustomers = customers_rdd.map(lambda line: (line.split(',')[0], line.split(',')[2])).cache()  # (CID, Surname)

# ---------------------------------------------------------------------------
# Part 1 - Numero di acquisti nel 2024 di OGNI cliente, 0 per chi non ha acquistato.
#          Output: CID,n   (righe = numero totale di clienti)
# ---------------------------------------------------------------------------
counts2024 = purchases_rdd \
    .filter(lambda line: line.startswith('2024/')) \
    .map(lambda line: (line.split(',')[1], 1)) \
    .reduceByKey(lambda a, b: a + b)                       # solo chi ha acquistato

# TECNICA A - leftOuterJoin: (CID, (Surname, n oppure None))
res1 = allCustomers.leftOuterJoin(counts2024) \
    .map(lambda p: (p[0], 0 if p[1][1] is None else p[1][1]))
res1.map(lambda p: p[0] + ',' + str(p[1])).saveAsTextFile(output_path1)

# TECNICA B - union con gli zeri + reduceByKey (soluzione 2023-02-02 v1):
#   allCustomers.map(lambda p: (p[0], 0)).union(counts2024).reduceByKey(lambda a, b: a + b)

# ---------------------------------------------------------------------------
# Part 2 - Clienti che NON hanno MAI acquistato. Output: CID,Surname
#          ANTI-JOIN: subtractByKey (tiene le chiavi del primo che NON sono nel secondo)
# ---------------------------------------------------------------------------
buyers = purchases_rdd.map(lambda line: (line.split(',')[1], None))   # duplicati: non importa
res2 = allCustomers.subtractByKey(buyers)
res2.map(lambda p: p[0] + ',' + p[1]).saveAsTextFile(output_path2)

# ALTRE FORME
# - Etichetta fissa ("NONE", "NoPurchases"): sugli assenti .mapValues(lambda v: 'NONE') e union
#   con i presenti (2024-02-05 P2, 2024-02-19 P2: vedi SP4 Part 1).
# - Complemento su valori (non coppie): rdd1.subtract(rdd2)  es. paesi MAI associati a case
#   con consumo alto = tutti i paesi .distinct() .subtract(paesi con almeno una casa "alta") (2023-02-02 P1)
# - "al massimo 2 (anche 0)" (2023-02-15 P2): NON contare chi ha <= 2 (gli 0 non compaiono!):
#   prendi chi ha > 2 e fai il complemento rispetto a tutte le citta'.
# - "12 - mesi con patch" (2022-07-04 P2): server assenti -> 12 (leftOuterJoin con default 12).
