# SP9 - STATISTICHE E FASCE  (versione DataFrame)
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession
from pyspark.sql import functions as F

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

customers = spark.read.csv('../data/Customers.txt', header=False).toDF('CID', 'Name', 'Surname', 'City', 'Country')
purchases = spark.read.csv('../data/Purchases.txt', header=False).toDF('Timestamp', 'CID', 'PID', 'Price') \
    .withColumn('Price', F.col('Price').cast('double'))
output_path1 = 'output1'
output_path2 = 'output2'

p2024 = purchases.filter(F.col('Timestamp').startswith('2024/'))

# Part 1 - piu' aggregazioni nello stesso agg
res1 = p2024.groupBy('CID').agg(
    F.count('*').alias('n'),
    F.sum('Price').alias('tot'),
    F.round(F.avg('Price'), 2).alias('avg'),
    F.max('Price').alias('max'),
    F.min('Price').alias('min'))
res1.write.csv(output_path1, header=False)

# Part 2 - fasce per paese (clienti con 0 acquisti inclusi)
counts = p2024.groupBy('CID').agg(F.count('*').alias('n'))
c = customers.join(counts, 'CID', 'left').withColumn('n', F.coalesce('n', F.lit(0)))
res2 = c.groupBy('Country').agg(
    F.sum(F.when(F.col('n') <= 1, 1).otherwise(0)).alias('low'),
    F.sum(F.when((F.col('n') >= 2) & (F.col('n') <= 5), 1).otherwise(0)).alias('medium'),
    F.sum(F.when(F.col('n') >= 6, 1).otherwise(0)).alias('high'))
res2.write.csv(output_path2, header=False)
