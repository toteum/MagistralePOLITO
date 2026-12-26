import pyspark

from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

observatories_path = 'Observatories.txt'
neobjects_path = 'NEObjects.txt'
observations_path = 'Observations.txt'

observatories_rdd = sc.textFile(observatories_path)
neobjects_rdd = sc.textFile(neobjects_path)
observations_rdd = sc.textFile(observations_path)

output_path1 = '/output1'
output_path2 = '/output2'

# Part 1

avgDim = neobjects_rdd.map(lambda l: float(l.split(",")[1])).mean()

def isRelevant(line):
    fields = line.split(",")
    return fields[3] == "False" and float (fields[1]) > avgDim

relevant = neobjects_rdd.filter(isRelevant).map(lambda l: (l.split(",")[0], None)).cache()

def from2023(line):
    fields = line.split(",")
    date = fields[2].split("-")
    year = date[0]
    return int(year) >= 2023
    

obs2023 = observations_rdd.filter(from2023).map(lambda l: (l.split(",")[0], l.split(",")[1]))

relObs = obs2023.join(relevant).mapValues(lambda v: v[0])

counts = relObs.mapValues(lambda v: 1).reduceByKey(lambda a, b: a + b)

counts.sortBy(lambda p: p[1], ascending=False)\
    .map(lambda p: p[0] + "," + str(p[1])).saveAsTextFile(output_path1)



# Part 2

more10Obs = relObs.distinct()\
                    .mapValues(lambda v: 1).\
                        reduceByKey(lambda a, b: a + b).\
                            filter(lambda p: p[1] >= 10)

neoOfInterest = relevant.subtractByKey(more10Obs)

neoObs = obs2023.distinct().join(neoOfInterest).mapValues(lambda v: v[0])

neoNotObserved = neoOfInterest.subtractByKey(obs2023.distinct()).mapValues(lambda v: "NONE")

res2 = neoObs.union(neoNotObserved)
res2.saveAsTextFile(output_path2)

