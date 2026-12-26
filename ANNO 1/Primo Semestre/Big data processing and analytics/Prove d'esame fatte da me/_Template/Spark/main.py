import pyspark

from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

input1_path = 'File1.txt'
input2_path = 'File2.txt'
input3_path = 'File3.txt'

input1_rdd = sc.textFile(input1_path)
input2_rdd = sc.textFile(input2_path)
input3_rdd = sc.textFile(input3_path)

output_path1 = '/output1'
output_path2 = '/output2'

# Part 1



# Part 2



