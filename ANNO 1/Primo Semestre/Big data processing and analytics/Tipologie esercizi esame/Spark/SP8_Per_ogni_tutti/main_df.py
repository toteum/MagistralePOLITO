# SP8 - "PER OGNI" / "IN TUTTI"  (versione DataFrame)
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession
from pyspark.sql import functions as F

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

products = spark.read.csv('../data/Products.txt', header=False).toDF('PID', 'Name', 'Category')
purchases = spark.read.csv('../data/Purchases.txt', header=False).toDF('Timestamp', 'CID', 'PID', 'Price')
output_path1 = 'output1'
output_path2 = 'output2'

# Part 1 - clienti che hanno comprato tutti i prodotti di una categoria
catTot = products.groupBy('Category').agg(F.count('*').alias('tot'))
custCat = purchases.join(products, 'PID') \
    .groupBy('CID', 'Category').agg(F.countDistinct('PID').alias('n'))
res1 = custCat.join(catTot, 'Category').filter(F.col('n') == F.col('tot')).select('Category', 'CID')
res1.write.csv(output_path1, header=False)

# Part 2 - clienti con acquisti in tutti e 4 i trimestri del 2024
res2 = purchases.filter(F.col('Timestamp').startswith('2024/')) \
    .withColumn('quarter', F.floor((F.substring('Timestamp', 6, 2).cast('int') - 1) / 3)) \
    .groupBy('CID').agg(F.countDistinct('quarter').alias('nq')) \
    .filter(F.col('nq') == 4).select('CID')
res2.write.csv(output_path2, header=False)
