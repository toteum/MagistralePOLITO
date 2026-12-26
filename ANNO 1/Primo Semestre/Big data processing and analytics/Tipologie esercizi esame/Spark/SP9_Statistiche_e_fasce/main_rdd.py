# SP9 - STATISTICHE MULTIPLE (count/sum/avg/min/max) E CLASSIFICAZIONE IN FASCE  (versione RDD)
# Statistiche: UN SOLO reduceByKey con una tupla (somma, conteggio, max, min) -> media alla fine.
# Fasce: classifico con una funzione che restituisce una tupla di contatori (1,0,0)/(0,1,0)/(0,0,1).
# Visto in: 2022-09-06 P2 (media per continente), 2023-06-21 P1-P2, 2023-09-21 P1,
#           2024-06-20 P1 (media), 2026-09-10 P1 (conteggio + media con soglie)
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

customers_rdd = sc.textFile('../data/Customers.txt')   # CID,Name,Surname,City,Country
purchases_rdd = sc.textFile('../data/Purchases.txt')   # Timestamp,CID,PID,Price
output_path1 = 'output1'
output_path2 = 'output2'

purchases2024 = purchases_rdd.filter(lambda line: line.startswith('2024/')).cache()

# ---------------------------------------------------------------------------
# Part 1 - Per ogni cliente (2024): numero acquisti, spesa totale, prezzo medio, massimo, minimo.
#          Output: CID,n,totale,media,max,min
# ---------------------------------------------------------------------------
def cid_stats(line):
    fields = line.split(',')
    price = float(fields[3])
    return (fields[1], (1, price, price, price))      # (count, sum, max, min)

stats = purchases2024.map(cid_stats) \
    .reduceByKey(lambda a, b: (a[0] + b[0], a[1] + b[1], max(a[2], b[2]), min(a[3], b[3])))

# la MEDIA si calcola SOLO alla fine (sum / count): mai fare la media delle medie
res1 = stats.map(lambda p: p[0] + ',' + str(p[1][0]) + ',' + str(p[1][1]) + ','
                 + str(round(p[1][1] / p[1][0], 2)) + ',' + str(p[1][2]) + ',' + str(p[1][3]))
res1.saveAsTextFile(output_path1)

# alternativa per la sola media: aggregateByKey / combineByKey, ma la tupla + reduceByKey basta.

# ---------------------------------------------------------------------------
# Part 2 - Per ogni paese, quanti clienti sono "low" (0 o 1 acquisti nel 2024, anche 0!),
#          "medium" (2..5) e "high" (>= 6).  Output: Country,low,medium,high   [schema 2023-06-21 P2]
# ---------------------------------------------------------------------------
counts = purchases2024.map(lambda line: (line.split(',')[1], 1)).reduceByKey(lambda a, b: a + b)
custCountry = customers_rdd.map(lambda line: (line.split(',')[0], line.split(',')[4]))

def band(n):
    if n >= 6:
        return (0, 0, 1)
    elif n >= 2:
        return (0, 1, 0)
    else:
        return (1, 0, 0)

# leftOuterJoin dall'anagrafica: i clienti senza acquisti hanno None -> 0 -> "low" (vedi SP7)
res2 = custCountry.leftOuterJoin(counts) \
    .map(lambda p: (p[1][0], band(0 if p[1][1] is None else p[1][1]))) \
    .reduceByKey(lambda a, b: (a[0] + b[0], a[1] + b[1], a[2] + b[2]))
res2.map(lambda p: p[0] + ',' + ','.join(str(x) for x in p[1])).saveAsTextFile(output_path2)

# Attenzione ai confini delle fasce: "between 20 and 5" = 5..20 inclusi; "fewer than 5" = < 5.
