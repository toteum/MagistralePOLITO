# SP1 - AGGREGAZIONE PER CHIAVE + SOGLIA  (versione DataFrame)
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession
from pyspark.sql import functions as F

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

customers_path = '../data/Customers.txt'
products_path = '../data/Products.txt'
purchases_path = '../data/Purchases.txt'

# File senza intestazione -> header=False e nomi delle colonne con toDF.
# (Se la traccia dice che con Spark SQL c'e' l'intestazione: header=True e niente toDF.)
customers = spark.read.csv(customers_path, header=False).toDF('CID', 'Name', 'Surname', 'City', 'Country')
purchases = spark.read.csv(purchases_path, header=False).toDF('Timestamp', 'CID', 'PID', 'Price')

output_path1 = 'output1'
output_path2 = 'output2'

# Part 1 - prodotti acquistati almeno 3 volte nel 2024 da clienti italiani
purchases2024 = purchases.filter(F.col('Timestamp').startswith('2024/'))
italian = customers.filter(F.col('Country') == 'Italy').select('CID')

res1 = purchases2024.join(italian, 'CID') \
    .groupBy('PID').agg(F.count('*').alias('n')) \
    .filter(F.col('n') >= 3)

res1.write.csv(output_path1, header=False)

# Part 2 - clienti con almeno 2 prodotti acquistati almeno 2 volte ciascuno nel 2024
res2 = purchases2024.groupBy('CID', 'PID').agg(F.count('*').alias('n')) \
    .filter(F.col('n') >= 2) \
    .groupBy('CID').agg(F.count('*').alias('numProducts')) \
    .filter(F.col('numProducts') >= 2)

res2.write.csv(output_path2, header=False)

# Equivalente Spark SQL della Part 1:
#   purchases.createOrReplaceTempView('purchases'); customers.createOrReplaceTempView('customers')
#   spark.sql("""SELECT PID, COUNT(*) AS n
#                FROM purchases p JOIN customers c ON p.CID = c.CID
#                WHERE p.Timestamp LIKE '2024/%' AND c.Country = 'Italy'
#                GROUP BY PID HAVING COUNT(*) >= 3""")
