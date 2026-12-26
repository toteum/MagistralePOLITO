# SP3 - CONFRONTO CON UN VALORE GLOBALE (massimo con pareggi, media, % del totale)  (RDD)
# Schema: calcolo il valore per chiave -> cache -> UN'azione per il valore globale
#         (max / mean / count: e' un solo numero, va bene sul driver) -> filter sul valore.
# Visto in: 2022-02-02 P2, 2022-09-06 P1-P2, 2024-02-05 P1, 2024-02-19 P1, 2026-01-27 P1, 2026-06-23 P1
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

customers_path = '../data/Customers.txt'   # CID,Name,Surname,City,Country
purchases_path = '../data/Purchases.txt'   # Timestamp,CID,PID,Price
customers_rdd = sc.textFile(customers_path)
purchases_rdd = sc.textFile(purchases_path)

output_path1 = 'output1'
output_path2 = 'output2'

purchases2024 = purchases_rdd.filter(lambda line: line.startswith('2024/')).cache()

# ---------------------------------------------------------------------------
# Part 1 - Cliente/i con il MASSIMO numero di prodotti DIVERSI acquistati nel 2024.
#          In caso di pareggio TUTTI. Output: CID
# ---------------------------------------------------------------------------
numProducts = purchases2024 \
    .map(lambda line: (line.split(',')[1], line.split(',')[2])) \
    .distinct() \
    .map(lambda p: (p[0], 1)) \
    .reduceByKey(lambda a, b: a + b) \
    .cache()                                  # riusato due volte: per il max e per il filter

maxProducts = numProducts.values().max()      # azione: UN numero sul driver -> ok
# alternativa: numProducts.values().reduce(lambda a, b: max(a, b))

res1 = numProducts.filter(lambda p: p[1] == maxProducts).keys()   # == max  -> tiene i pareggi
res1.saveAsTextFile(output_path1)

# NO: numProducts.sortBy(...).take(1) -> perde i pareggi.
# NO: collect() di tutto l'RDD per cercare il max in Python.

# ---------------------------------------------------------------------------
# Part 2 - Mesi del 2024 in cui ha acquistato almeno il 30% dei clienti (distinti).
#          La % e' rispetto al numero TOTALE di clienti (Customers.txt). Output: mese (MM)
# ---------------------------------------------------------------------------
numCustomers = customers_rdd.count()          # azione: un numero
threshold = 0.3 * numCustomers                # tenere il FLOAT: int(0.3 * 7) = 2 sarebbe sbagliato

res2 = purchases2024 \
    .map(lambda line: (line[5:7], line.split(',')[1])) \
    .distinct() \
    .map(lambda p: (p[0], 1)) \
    .reduceByKey(lambda a, b: a + b) \
    .filter(lambda p: p[1] >= threshold) \
    .keys()
res2.saveAsTextFile(output_path2)

# VARIANTI
# - due massimi insieme (2022-09-06 P2, 2024-02-19 P1): valori (a, b) e
#     maxA, maxB = rdd.values().reduce(lambda x, y: (max(x[0], y[0]), max(x[1], y[1])))
#   poi filter(a == maxA and b == maxB)  oppure  (a == maxA or b == maxB)
# - media globale (2024-02-05): avg = rdd.map(lambda l: float(l.split(',')[1])).mean()
#   poi filter(dim > avg). Passare avg alla lambda e' lecito (variabile Python catturata).
# - minimo: .min() e filter == min
