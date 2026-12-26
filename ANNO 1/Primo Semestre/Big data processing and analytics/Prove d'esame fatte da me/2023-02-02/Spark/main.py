import pyspark

from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

houses_path = 'Houses.txt'
dailyPowerConsumption_path = 'File2.txt'


houses_rdd = sc.textFile(houses_path)
DailyPowerConsumption_rdd = sc.textFile(dailyPowerConsumption_path)

outPart1_path = '/outPart1'
outPart2_path = '/outPart2'

# Part 1
# Country without houses that are characterized by high average daily consumption in the year 2022 (more than 30 kWh average daily consumption)

# filter only the readings associated with year 2022
consumption_2022_rdd = DailyPowerConsumption_rdd.filter(lambda s: s.split(',')[1].startswith('2022'))

# compute the total amount of energy consumed in year 2022 for each house
# key = houseID
# value = kWh consumed in year 2022

def compute_total_consumption(line):
    parts = line.split(',')
    house_id = parts[0]
    consumption = float(parts[2])
    return (house_id, consumption)

total_consumption_2022_rdd = consumption_2022_rdd.map(compute_total_consumption)\
                                                    .reduceByKey(lambda a, b: a + b)

# average daily consumption for each house in year 2022
average_daily_consumption_2022_rdd = total_consumption_2022_rdd.map(lambda x: (x[0], x[1] / 365))\
                                                                    .filter(lambda x: x[1] > 30)

# compute the pairRDD house -> country
# key = houseID
# value = country

def get_house_country(line):
    parts = line.split(',')
    house_id = parts[0]
    country = parts[2]
    return (house_id, country)

house_country_rdd = houses_rdd.map(get_house_country)

# join the two RDDs to get the countries with high average daily consumption houses

countries_with_high_consumption_rdd = house_country_rdd.join(average_daily_consumption_2022_rdd)\
                                                        .map(lambda x: x[1][0])

# compute an RDD with all the countries
# and subtract the countries with at least one house with high avg power consumption

result_countries_rdd = house_country_rdd.map(lambda x: x[1]).distinct()\
                                            .subtract(countries_with_high_consumption_rdd)

result_countries_rdd.saveAsTextFile(outPart1_path)

# Part 2

# the numeber of cities with many houses with high power consuption in the year 2021 for each country (with at least 500 houses with high power consumption in the year 2021) (greater than 10000 kWh annual consumption)

consumption_2021_rdd = DailyPowerConsumption_rdd.filter(lambda s: s.split(',')[1].startswith('2021'))

def compute_total_consumption_2021(line):
    parts = line.split(',')
    house_id = parts[0]
    consumption = float(parts[2])
    return (house_id, consumption)

high_total_consumption_2021_rdd = consumption_2021_rdd.map(compute_total_consumption_2021)\
                                                    .reduceByKey(lambda a, b: a + b).filter(lambda x: x[1] > 10000)

def city_house_country(line):
    parts = line.split(',')
    house_id = parts[0]
    city = parts[1]
    country = parts[2]
    return (house_id, (city, country))

city_house_country_rdd = houses_rdd.map(city_house_country)

high_consumption_city_country_rdd = high_total_consumption_2021_rdd.join(city_house_country_rdd)\
                                                                    .map(lambda x: (x[1][1], 1))\
                                                                    .reduceByKey(lambda a, b: a + b)\
                                                                    .filter(lambda x: x[1] >= 500)

country_city_count_rdd = high_consumption_city_country_rdd.map(lambda x: (x[0][1], 1))\
                                                        .reduceByKey(lambda a, b: a + b)

country_zero_rdd = house_country_rdd.map(lambda x: (x[1], 0))

country_city_count_with_zero_rdd = country_city_count_rdd.union(country_zero_rdd)\
                                                        .reduceByKey(lambda a, b: a + b)

country_city_count_with_zero_rdd.saveAsTextFile(outPart2_path)
