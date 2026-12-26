# SP4 - MASSIMO PER GRUPPO (argmax per gruppo, con pareggi)  (versione RDD)
# Schema in 3 passi:
#   (a) valore per (gruppo, elemento)          -> reduceByKey
#   (b) massimo per gruppo                      -> reduceByKey(max)
#   (c) tengo gli elementi con valore == massimo del LORO gruppo -> join sul gruppo + filter
# Il massimo NON e' un solo numero (uno per gruppo): niente azioni sul driver, serve un join.
# Visto in: 2024-02-19 P2, 2024-06-20 P2, 2024-09-12 P2, 2025-02-21 P2, 2025-06-12 P2, 2026-06-23 P2
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

products_rdd = sc.textFile('../data/Products.txt')     # PID,Name,Category
purchases_rdd = sc.textFile('../data/Purchases.txt')   # Timestamp,CID,PID,Price

output_path1 = 'output1'
output_path2 = 'output2'

purchases2024 = purchases_rdd.filter(lambda line: line.startswith('2024/')) \
    .map(lambda line: (line.split(',')[2], line.split(',')[1])) \
    .cache()                                                        # (PID, CID)
productCategory = products_rdd \
    .map(lambda line: (line.split(',')[0], line.split(',')[2])) \
    .cache()                                                        # (PID, Category)

# ---------------------------------------------------------------------------
# Part 1 - Per ogni categoria, il/i prodotto/i acquistato/i dal MAGGIOR numero di clienti
#          DISTINTI nel 2024. Categorie senza acquisti -> (Category, NoPurchases)  [2024-02-19]
#          Output: Category,PID
# ---------------------------------------------------------------------------
# (a) clienti distinti per prodotto
productNumCustomers = purchases2024.distinct() \
    .map(lambda p: (p[0], 1)) \
    .reduceByKey(lambda a, b: a + b)                                # (PID, n)

# aggancio la categoria: (PID, (n, Category)) -> (Category, (PID, n))
catProdN = productNumCustomers.join(productCategory) \
    .map(lambda p: (p[1][1], (p[0], p[1][0]))) \
    .cache()

# (b) massimo per categoria
catMax = catProdN.mapValues(lambda v: v[1]).reduceByKey(lambda a, b: max(a, b))   # (Category, max)

# (c) join sul gruppo e filtro "== massimo"
res1 = catProdN.join(catMax) \
    .filter(lambda p: p[1][0][1] == p[1][1]) \
    .map(lambda p: (p[0], p[1][0][0]))                              # (Category, PID)

# categorie senza acquisti: tutte le categorie MENO quelle presenti nel risultato
noPurchases = productCategory.values().distinct() \
    .subtract(res1.keys()) \
    .map(lambda c: (c, 'NoPurchases'))

res1.union(noPurchases).map(lambda p: p[0] + ',' + p[1]).saveAsTextFile(output_path1)

# ---------------------------------------------------------------------------
# Part 2 - Per ogni cliente, la/le categoria/e in cui ha fatto PIU' acquisti nel 2024
#          (pareggi: tutte). Output: CID,Category
#          Versione alternativa del passo (c): join sulla coppia (gruppo, massimo).
# ---------------------------------------------------------------------------
custCatN = purchases2024.join(productCategory) \
    .map(lambda p: ((p[1][0], p[1][1]), 1)) \
    .reduceByKey(lambda a, b: a + b) \
    .cache()                                                        # ((CID, Cat), n)

custMax = custCatN.map(lambda p: (p[0][0], p[1])).reduceByKey(max)  # (CID, max)

# chiave = (CID, n) da entrambe le parti: il join tiene solo le coppie con n == max
res2 = custCatN.map(lambda p: ((p[0][0], p[1]), p[0][1])) \
    .join(custMax.map(lambda p: (p, None))) \
    .map(lambda p: p[0][0] + ',' + p[1][0])
res2.saveAsTextFile(output_path2)

# ALTERNATIVA senza join (solo se gli elementi per gruppo sono POCHI): groupByKey + max in Python
#   def best(kv):
#       items = list(kv[1])                       # [(PID, n), ...] del gruppo: tutto in memoria!
#       m = max(n for pid, n in items)
#       return [(kv[0], pid) for pid, n in items if n == m]
#   catProdN.groupByKey().flatMap(best)
# Con gruppi grandi groupByKey porta tutto in memoria: preferire reduceByKey + join.
