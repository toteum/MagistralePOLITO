# SP5 - TOP-K E ORDINAMENTO  (versione DataFrame): orderBy + limit
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession
from pyspark.sql import functions as F

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

purchases = spark.read.csv('../data/Purchases.txt', header=False).toDF('Timestamp', 'CID', 'PID', 'Price')
output_path1 = 'output1'
output_path2 = 'output2'

p2024 = purchases.filter(F.col('Timestamp').startswith('2024/')).cache()

# Part 1 - top 3 clienti per spesa
res1 = p2024.groupBy('CID').agg(F.sum(F.col('Price').cast('double')).alias('spending')) \
    .orderBy(F.col('spending').desc()) \
    .limit(3)
res1.write.csv(output_path1, header=False)

# Part 2 - prodotti ordinati per numero di acquisti decrescente, poi PID crescente
res2 = p2024.groupBy('PID').agg(F.count('*').alias('n')) \
    .orderBy(F.col('n').desc(), F.col('PID').asc())
res2.write.csv(output_path2, header=False)

# Spark SQL: SELECT CID, SUM(Price) AS s FROM p GROUP BY CID ORDER BY s DESC LIMIT 3
