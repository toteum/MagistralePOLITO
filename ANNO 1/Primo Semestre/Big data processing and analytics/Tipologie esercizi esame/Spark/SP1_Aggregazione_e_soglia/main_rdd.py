# SP1 - AGGREGAZIONE PER CHIAVE + SOGLIA  (versione RDD)
# Mattone base di quasi tutti gli esercizi: filtro -> (chiave, valore) -> reduceByKey -> filter.
# Visto in: 2022-07-04 P1, 2023-02-02 P2, 2025-02-04 P1, 2025-02-21 P1, 2025-06-12 P1, 2026-02-10 P2
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

customers_path = '../data/Customers.txt'   # CID,Name,Surname,City,Country
products_path = '../data/Products.txt'     # PID,Name,Category
purchases_path = '../data/Purchases.txt'   # Timestamp,CID,PID,Price

customers_rdd = sc.textFile(customers_path)
purchases_rdd = sc.textFile(purchases_path)

output_path1 = 'output1'   # all'esame: '/output1'
output_path2 = 'output2'   # all'esame: '/output2'

# ---------------------------------------------------------------------------
# Part 1 - Prodotti acquistati ALMENO 3 volte nel 2024 da clienti ITALIANI.
#          Output: PID,numeroAcquisti
# ---------------------------------------------------------------------------

# (1) FILTRO il prima possibile (anno) e tengo solo i campi che servono.
#     Chiave = CID perche' devo "agganciare" il paese del cliente con un join.
purchases2024 = purchases_rdd \
    .filter(lambda line: line.startswith('2024/')) \
    .map(lambda line: (line.split(',')[1], line.split(',')[2]))      # (CID, PID)

# (2) Filtro tramite un'altra tabella = SEMI-JOIN: (CID, None) solo per gli italiani.
#     Il join con un RDD gia' filtrato fa da filtro (righe senza corrispondenza spariscono).
italianCustomers = customers_rdd \
    .filter(lambda line: line.split(',')[4] == 'Italy') \
    .map(lambda line: (line.split(',')[0], None))                    # (CID, None)

# (3) join -> (CID, (PID, None)) ; poi nuova chiave = PID, valore = 1
#     (4) reduceByKey = conteggio per chiave (shuffle con pre-aggregazione locale)
#     (5) filter sulla soglia ("at least" -> >=)
res1 = purchases2024.join(italianCustomers) \
    .map(lambda p: (p[1][0], 1)) \
    .reduceByKey(lambda a, b: a + b) \
    .filter(lambda p: p[1] >= 3)

res1.map(lambda p: p[0] + ',' + str(p[1])).saveAsTextFile(output_path1)

# ---------------------------------------------------------------------------
# Part 2 - DUE LIVELLI di aggregazione (come MR3): clienti con almeno 2 prodotti
#          "fidelizzati", cioe' acquistati almeno 2 volte ciascuno nel 2024.
#          Output: CID,numeroProdottiFidelizzati
# ---------------------------------------------------------------------------

# livello 1: chiave = (CID, PID) -> numero di acquisti della coppia
pairCounts = purchases2024 \
    .map(lambda p: ((p[0], p[1]), 1)) \
    .reduceByKey(lambda a, b: a + b) \
    .filter(lambda p: p[1] >= 2)

# livello 2: chiave = CID -> numero di coppie che hanno superato la soglia
res2 = pairCounts \
    .map(lambda p: (p[0][0], 1)) \
    .reduceByKey(lambda a, b: a + b) \
    .filter(lambda p: p[1] >= 2)

res2.map(lambda p: p[0] + ',' + str(p[1])).saveAsTextFile(output_path2)

# NOTE
# - purchases2024 e' usato due volte: con file grandi conviene .cache() quando lo si definisce.
# - Se la "tabella filtro" e' piccola (pochi clienti italiani) si puo' evitare il join:
#     italianSet = set(italianCustomers.keys().collect())   # azione sul driver, ok solo se PICCOLO
#     purchases2024.filter(lambda p: p[0] in italianSet)
#   Con file grandi (es. "millions of users") usa il join.
