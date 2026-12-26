import pyspark

from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

companies_path = 'Companies.txt'
datacenters_path = 'DataCenters.txt'
consumption_path = 'DailyPowerConsumption.txt'

companies_rdd = sc.textFile(companies_path)
datacenters_rdd = sc.textFile(datacenters_path)
consumption_rdd = sc.textFile(consumption_path)

output_path1 = '/output1'
output_path2 = '/output2'

# Part 1

# filter only the dates with high power consumption (greater than 1000 kWh)
high_consumption_rdd = consumption_rdd.filter(lambda line: float(line.split(',')[2]) > 1000).map(lambda line: (line.split(',')[1], 1)).reduceByKey(lambda a, b: a + b)

result1 = high_consumption_rdd.filter(lambda x: x[1] >= int(datacenters_rdd.count() * 0.9)).map(lambda x: (x[0], x[1])).keys()

result1.saveAsTextFile(output_path1);


# Part 2



