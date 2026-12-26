# SP4 - MASSIMO PER GRUPPO  (versione DataFrame): groupBy max + join (oppure Window)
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

p2024 = purchases.filter(F.col('Timestamp').startswith('2024/')).join(products, 'PID').cache()

# Part 1 - per categoria il/i prodotto/i con piu' clienti distinti; NoPurchases per le categorie vuote
catProd = p2024.groupBy('Category', 'PID').agg(F.countDistinct('CID').alias('n'))
catMax = catProd.groupBy('Category').agg(F.max('n').alias('maxN'))
best = catProd.join(catMax, 'Category').filter(F.col('n') == F.col('maxN')).select('Category', 'PID')

noPurch = products.select('Category').distinct() \
    .join(best, 'Category', 'left_anti') \
    .withColumn('PID', F.lit('NoPurchases'))
best.union(noPurch).write.csv(output_path1, header=False)

# Part 2 - per cliente la/le categoria/e con piu' acquisti
custCat = p2024.groupBy('CID', 'Category').agg(F.count('*').alias('n'))
custMax = custCat.groupBy('CID').agg(F.max('n').alias('maxN'))
res2 = custCat.join(custMax, 'CID').filter(F.col('n') == F.col('maxN')).select('CID', 'Category')
res2.write.csv(output_path2, header=False)

# Alternativa con Window (se vista a lezione):
#   from pyspark.sql.window import Window
#   w = Window.partitionBy('CID')
#   custCat.withColumn('maxN', F.max('n').over(w)).filter('n = maxN')
