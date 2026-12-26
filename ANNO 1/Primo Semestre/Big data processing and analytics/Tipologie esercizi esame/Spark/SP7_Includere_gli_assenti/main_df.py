# SP7 - INCLUDERE GLI ASSENTI  (versione DataFrame): left join + coalesce, left_anti join
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession
from pyspark.sql import functions as F

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

customers = spark.read.csv('../data/Customers.txt', header=False).toDF('CID', 'Name', 'Surname', 'City', 'Country')
purchases = spark.read.csv('../data/Purchases.txt', header=False).toDF('Timestamp', 'CID', 'PID', 'Price')
output_path1 = 'output1'
output_path2 = 'output2'

counts = purchases.filter(F.col('Timestamp').startswith('2024/')).groupBy('CID').agg(F.count('*').alias('n'))

# Part 1 - left join dall'anagrafica + coalesce(n, 0)
res1 = customers.select('CID').join(counts, 'CID', 'left') \
    .withColumn('n', F.coalesce(F.col('n'), F.lit(0)))
res1.write.csv(output_path1, header=False)

# Part 2 - anti join: clienti senza nessun acquisto
res2 = customers.join(purchases.select('CID'), 'CID', 'left_anti').select('CID', 'Surname')
res2.write.csv(output_path2, header=False)

# Spark SQL:
#   SELECT c.CID, COALESCE(n, 0) FROM customers c LEFT OUTER JOIN counts k ON c.CID = k.CID
#   SELECT CID, Surname FROM customers WHERE CID NOT IN (SELECT CID FROM purchases)
