# BigData Exam 20220906 - Spark

## Input data

- **Companies.txt** (more than 100 companies): `CodC,CompanyName,Headquarters-Country`
  e.g. `C12,Databricks,United States of America`
- **DataCenters.txt** (more than 10000 data centers; each owned by one single company;
  each company owns at least one data center): `CodDC,CodC,City,Country,Continent`
  e.g. `DC21,C12,Nice,France,Europe`
- **DailyPowerConsumption.txt**: `CodDC,Date,kWh`
  Primary key (CodDC,Date): each combination occurs at most once. Date format YYYY/MM/DD.
  e.g. `DC21,2021/01/12,360`

## Exercise 2 - Spark (19 points)

One single application. Five arguments: Companies.txt, DataCenters.txt,
DailyPowerConsumption.txt, and two output folders "outPart1/" and "outPart2/".

1. **Dates with high power consumption in many data centers.** The first part of this
   application selects the dates on which at least 90% of the data centers consumed at
   least 1000 kWh (at least 1000 kWh in each data center). Store the selected dates in
   the first HDFS output folder (one date per line).

2. **Continent(s) with the highest average power consumption per data center in the year
   2021 and the highest number of data centers.** This second part of the application
   selects the continent(s) with (i) the highest average power consumption per data center
   in the year 2021 and (ii) the highest number of data centers. This second part of the
   application selects only the continent(s) satisfying both constraints. Given a continent,
   its average power consumption per data center in 2021 is the sum of the power
   consumption of all its data centers in 2021 divided by the number of data centers in
   that continent. In case of a tie, the application selects all the continents that satisfy both
   constraints. Store the selected continent(s) in the second HDFS output folder (one
   continent per output line).

   Note. Suppose all data centers had a power consumption greater than zero in 2021.

- You do not need to report imports. Focus on the content of the main method.
- `sc` and `spark` have been already set.
