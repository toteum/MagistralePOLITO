# BigData Exam 20220906 - Hadoop

## Part I - Multiple choice (one right answer each)

### 1. (2 points)
Consider the following Spark application.

```java
public class SparkDriver {
    public static void main(String[] args) {
        SparkConf conf = new SparkConf().setAppName("Spark Code");
        JavaSparkContext sc = new JavaSparkContext(conf);

        // Read a first input file
        JavaRDD<String> Temp1RDD = sc.textFile("Temperature1.txt"); //lazy
        // Print on the standard output the number of elements of Temp1RDD
        System.out.println(Temp1RDD.count()); // 1st read temp1

        // Read a second input file
        JavaRDD<String> Temp2RDD = sc.textFile("Temperature2.txt"); // lazy
        // Print on the standard output the number of elements of Temp2RDD
        System.out.println(Temp2RDD.count()); // 1st read temp 2

        // Create an RDD that contains the intersection of Temp1RDD and Temp2RDD
        JavaRDD<String> IntersectionRDD = Temp1RDD.intersection(Temp2RDD); // lazy, interaction è una trasformazione non un'azione, lo shuffle avviene solo quando parte un'azione
        // Print on the standard output the number of elements of IntersectionRDD
        System.out.println(IntersectionRDD.count()); // 2nd read temp 1 e 2

        sc.close();
    }
}
```

Suppose the input files Temperature1.txt and Temperature2.txt are read from HDFS.
Suppose this Spark application is executed only 1 time. Which one of the following
statements is true?

a) This application reads the content of Temperature1.txt 1 time and the content of Temperature2.txt 1 time.
b) This application reads the content of Temperature1.txt 2 times and the content of Temperature2.txt 1 time.
c) This application reads the content of Temperature1.txt 2 times and the content of Temperature2.txt 2 times.
d) This application reads the content of Temperature1.txt 3 times and the content of Temperature2.txt 3 times.

### 2. (2 points)
Consider the input HDFS folder myFolder that contains the following two files:

- ProfilesItaly.txt, three lines:
  ```
  Kevin,Rome
  Luca,Rome
  Candy,Naples
  ```
- ProfilesFrance.txt, two lines:
  ```
  Paolo,Paris
  Kevin,Nice
  ```

Suppose that you are using a Hadoop cluster that can potentially run up to 2 instances
of the mapper class in parallel. Suppose the HDFS block size is 2048MB. Suppose to
execute a MapReduce application for Hadoop that analyzes the content of myFolder.
Suppose the map phase emits the following key-value pairs (the key part is a city while
the value part is the length of the city name):

("Rome", 4) ("Rome", 4) ("Naples", 6) ("Paris", 5) ("Nice", 4)

Suppose the number of instances of the reducer class is set to 3 and suppose the
reduce method of the reducer class sums the values associated with each key and
emits one pair (city, sum values) for each key. Suppose the following pairs are emitted,
overall, by the reduce phase:

("Rome", 8) ("Naples", 6) ("Paris", 5) ("Nice", 4)

Considering all the instances of the mapper class, overall, how many times is the map
method invoked?

a) 2
b) 3
c) 4
d) 5

## Part II - Input data

MonitorDataCenters monitors the power consumption of data centers around the world.

- **Companies.txt** (more than 100 companies), one line per company:
  `CodC,CompanyName,Headquarters-Country`
  e.g. `C12,Databricks,United States of America`
- **DataCenters.txt** (more than 10000 data centers; each data center is owned by one
  single company; each company owns at least one data center), one line per data center:
  `CodDC,CodC,City,Country,Continent`
  e.g. `DC21,C12,Nice,France,Europe`
- **DailyPowerConsumption.txt**: `CodDC,Date,kWh`
  Primary key (CodDC,Date): each combination occurs at most once. Date format YYYY/MM/DD.
  e.g. `DC21,2021/01/12,360`

## Exercise 1 - MapReduce and Hadoop (8 points)

### Exercise 1.1
Design a single application, based on MapReduce and Hadoop, and write the
corresponding Java code, to address the following point:

1. **Data centers with an increasing number of dates with high power consumption
   (kWh>1000) in the last year.** The application considers only the lines of
   DailyPowerConsumption.txt associated with high power consumption (kWh greater
   than 1000) and selects the data centers for which the number of dates with high power
   consumption in the year 2021 is greater than the number of dates with high power
   consumption in the year 2020. Store the identifiers (CodDC) of the selected data
   centers in the output HDFS folder.

The input is DailyPowerConsumption.txt and has been already set. The name of the
output folder has been already set.

- Write only the content of the Mapper and Reducer classes (map and reduce methods,
  setup and cleanup if needed). The content of the Driver must not be reported.
- Use Exercises 1.2 and 1.3 to specify the number of instances of the reducer class for each job.
- If your application is based on two jobs, specify which methods are associated with the
  first job and which are associated with the second job.
- If you need personalized classes, report for each of them: name, attributes/fields
  (data type and name), personalized methods (e.g. toString()); get/set are automatically defined.

### Exercise 1.2 - Number of instances of the reducer - Job 1
(a) 0
(b) exactly 1
(c) any number >=1 (i.e., the reduce phase can be parallelized)

### Exercise 1.3 - Number of instances of the reducer - Job 2
(a) One single job is needed
(b) 0
(c) exactly 1
(d) any number >=1 (i.e., the reduce phase can be parallelized)

---

## Risposte

### Multiple choice
1. c
2. d, perché il map method viene invocato per ogni riga in input

### Esercizio MapReduce
- 1.2 (reducer job 1): c
- 1.3 (reducer job 2): a
- Metodi del job 1 / job 2: 
- Classi personalizzate:
