# SP8 - "PER OGNI" / "IN TUTTI" (copertura completa)  (versione RDD)
# "in all the twelve months", "at least one episode of EACH season", "every product of the category"
# Schema: conto gli elementi DISTINTI coperti da ogni entita' e li confronto con il NUMERO ATTESO.
#   - numero atteso fisso (12 mesi, 4 trimestri)  -> filter(n == 12)
#   - numero atteso diverso per gruppo (stagioni di ogni serie, prodotti di ogni categoria)
#     -> lo calcolo in un RDD (gruppo, totale) e faccio join sulla coppia (gruppo, totale)
# Visto in: 2022-02-02 P1 (12 mesi), 2023-09-21 P2 (ogni stagione), 2023-02-15 P1 (trimestri)
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

products_rdd = sc.textFile('../data/Products.txt')     # PID,Name,Category
purchases_rdd = sc.textFile('../data/Purchases.txt')   # Timestamp,CID,PID,Price
output_path1 = 'output1'
output_path2 = 'output2'

# ---------------------------------------------------------------------------
# Part 1 - Per ogni categoria, i clienti che hanno acquistato TUTTI i prodotti di quella
#          categoria (in qualsiasi anno). Output: Category,CID      [schema di 2023-09-21 P2]
# ---------------------------------------------------------------------------
productCategory = products_rdd.map(lambda line: (line.split(',')[0], line.split(',')[2])).cache()

# numero atteso per gruppo: quanti prodotti ha ogni categoria
catNumProducts = productCategory.map(lambda p: (p[1], 1)).reduceByKey(lambda a, b: a + b)   # (Cat, tot)

# per ogni (cliente, categoria): quanti prodotti DIVERSI di quella categoria ha comprato
custCatN = purchases_rdd \
    .map(lambda line: (line.split(',')[2], line.split(',')[1])) \
    .distinct() \
    .join(productCategory) \
    .map(lambda p: ((p[1][0], p[1][1]), 1)) \
    .reduceByKey(lambda a, b: a + b)                                  # ((CID, Cat), n)

# join sulla coppia (Cat, n) == (Cat, tot): resta solo chi ha n == tot
res1 = custCatN.map(lambda p: ((p[0][1], p[1]), p[0][0])) \
    .join(catNumProducts.map(lambda p: (p, None))) \
    .map(lambda p: p[0][0] + ',' + p[1][0])
res1.saveAsTextFile(output_path1)

# ---------------------------------------------------------------------------
# Part 2 - Clienti che hanno acquistato in TUTTI e 4 i trimestri del 2024. Output: CID
#          (numero atteso fisso = 4)                                 [schema di 2022-02-02 P1]
# ---------------------------------------------------------------------------
def cid_quarter(line):
    fields = line.split(',')
    month = int(fields[0].split('/')[1])
    return (fields[1], (month - 1) // 3)          # trimestri 0..3

res2 = purchases_rdd \
    .filter(lambda line: line.startswith('2024/')) \
    .map(cid_quarter) \
    .distinct() \
    .map(lambda p: (p[0], 1)) \
    .reduceByKey(lambda a, b: a + b) \
    .filter(lambda p: p[1] == 4) \
    .keys()
res2.saveAsTextFile(output_path2)

# ERRORE TIPICO: dimenticare distinct -> 4 acquisti nello stesso trimestre contano come "4 trimestri".
# Se la condizione per periodo e' piu' complessa (2022-02-02: installazioni > rimozioni NEL MESE),
# prima si calcola la condizione per (entita', periodo), si filtra, POI si contano i periodi.
