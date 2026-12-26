# SP3 - VALORE GLOBALE E PAREGGI  (versione DataFrame)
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

p2024 = purchases.filter(F.col('Timestamp').startswith('2024/')).cache()

# Part 1 - clienti con il massimo numero di prodotti diversi nel 2024 (tutti i pari merito)
numProducts = p2024.groupBy('CID').agg(F.countDistinct('PID').alias('n')).cache()
maxN = numProducts.agg(F.max('n')).first()[0]          # un numero sul driver
res1 = numProducts.filter(F.col('n') == maxN).select('CID')
res1.write.csv(output_path1, header=False)
# Senza azione sul driver: crossJoin con il massimo
#   numProducts.crossJoin(numProducts.agg(F.max('n').alias('m'))).filter('n = m')

# Part 2 - mesi del 2024 con almeno il 30% dei clienti
numCustomers = customers.count()
res2 = p2024.withColumn('month', F.substring('Timestamp', 6, 2)) \
    .groupBy('month').agg(F.countDistinct('CID').alias('n')) \
    .filter(F.col('n') >= 0.3 * numCustomers) \
    .select('month')
res2.write.csv(output_path2, header=False)

# Spark SQL Part 1:
#   SELECT CID FROM numProducts WHERE n = (SELECT MAX(n) FROM numProducts)
