# SP5 - TOP-K E ORDINAMENTO  (versione RDD)
# top(k, key=...) / takeOrdered(k, key=...) sono AZIONI: restituiscono una lista Python di k
# elementi sul driver (ok perche' k e' piccolo). Per salvarli: sc.parallelize(lista).
# Visto in: 2024-02-05 P1 (sortBy decrescente), 2024-06-20 P1 (top 3), 2026-02-10 P1 (top 10)
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

purchases_rdd = sc.textFile('../data/Purchases.txt')   # Timestamp,CID,PID,Price

output_path1 = 'output1'
output_path2 = 'output2'

purchases2024 = purchases_rdd.filter(lambda line: line.startswith('2024/')).cache()

# ---------------------------------------------------------------------------
# Part 1 - Top-3 clienti per spesa totale nel 2024. Output: CID,spesa
# ---------------------------------------------------------------------------
spending = purchases2024 \
    .map(lambda line: (line.split(',')[1], float(line.split(',')[3]))) \
    .reduceByKey(lambda a, b: a + b)

top3 = spending.top(3, key=lambda p: p[1])        # lista Python, ordine decrescente
# equivalente: spending.takeOrdered(3, key=lambda p: -p[1])

sc.parallelize(top3).map(lambda p: p[0] + ',' + str(p[1])).saveAsTextFile(output_path1)

# Pareggi: top(k) ne prende esattamente k, scegliendo arbitrariamente tra i pari merito
# al k-esimo posto. Se la traccia vuole "tutti quelli con valore >= del k-esimo":
#   kth = top3[-1][1]; spending.filter(lambda p: p[1] >= kth)

# ---------------------------------------------------------------------------
# Part 2 - TUTTI i prodotti ordinati per numero di acquisti 2024 decrescente
#          (a parita', PID crescente). Output: PID,numeroAcquisti
# ---------------------------------------------------------------------------
res2 = purchases2024 \
    .map(lambda line: (line.split(',')[2], 1)) \
    .reduceByKey(lambda a, b: a + b) \
    .sortBy(lambda p: (-p[1], p[0]))              # trasformazione (non azione): resta distribuito
res2.map(lambda p: p[0] + ',' + str(p[1])).saveAsTextFile(output_path2)
# sortBy(lambda p: p[1], ascending=False) se non serve il secondo criterio.
# saveAsTextFile mantiene l'ordine (part-00000, part-00001, ... in sequenza).
