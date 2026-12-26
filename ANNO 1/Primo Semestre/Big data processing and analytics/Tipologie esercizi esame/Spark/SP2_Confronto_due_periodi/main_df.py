# SP2 - CONFRONTO TRA DUE PERIODI  (versione DataFrame): somma condizionale con F.when
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession
from pyspark.sql import functions as F

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

purchases_path = '../data/Purchases.txt'
purchases = spark.read.csv(purchases_path, header=False).toDF('Timestamp', 'CID', 'PID', 'Price')

output_path1 = 'output1'
output_path2 = 'output2'

p = purchases.withColumn('year', F.substring('Timestamp', 1, 4)) \
    .filter(F.col('year').isin('2023', '2024')) \
    .cache()

# Part 1 - prodotti con piu' acquisti nel 2024 che nel 2023
res1 = p.groupBy('PID').agg(
        F.sum(F.when(F.col('year') == '2024', 1).otherwise(0)).alias('n2024'),
        F.sum(F.when(F.col('year') == '2023', 1).otherwise(0)).alias('n2023')) \
    .filter(F.col('n2024') > F.col('n2023'))
res1.write.csv(output_path1, header=False)

# Part 2 - clienti con almeno 2 acquisti in entrambi gli anni
res2 = p.groupBy('CID').agg(
        F.sum(F.when(F.col('year') == '2023', 1).otherwise(0)).alias('n2023'),
        F.sum(F.when(F.col('year') == '2024', 1).otherwise(0)).alias('n2024')) \
    .filter((F.col('n2023') >= 2) & (F.col('n2024') >= 2)) \
    .select('CID')
res2.write.csv(output_path2, header=False)

# Spark SQL:  SELECT PID, SUM(CASE WHEN year='2024' THEN 1 ELSE 0 END) AS n2024, ...
#             FROM p GROUP BY PID HAVING n2024 > n2023
