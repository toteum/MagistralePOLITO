# SP6 - CONTEGGIO DI DISTINTI  (versione DataFrame): countDistinct
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession
from pyspark.sql import functions as F

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

purchases = spark.read.csv('../data/Purchases.txt', header=False).toDF('Timestamp', 'CID', 'PID', 'Price')
output_path1 = 'output1'
output_path2 = 'output2'

res1 = purchases.filter(F.col('Timestamp').startswith('2024/')) \
    .groupBy('CID').agg(F.countDistinct('PID').alias('n'))
res1.write.csv(output_path1, header=False)

res2 = purchases.groupBy('PID').agg(F.countDistinct('CID').alias('n')) \
    .filter(F.col('n') >= 4)
res2.write.csv(output_path2, header=False)

# Spark SQL: SELECT CID, COUNT(DISTINCT PID) FROM purchases WHERE Timestamp LIKE '2024/%' GROUP BY CID
