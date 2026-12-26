# BigData Exam 20240205 - Spark

## Input data

- **Observatories.txt** (più di 100.000.000 osservatori, non sta in memoria):
  `ObservatoryID,Name,Lat,Lon,Country,Continent,Amateur`
  e.g. `OB202,Galileo Observatory,41.9028,12.4964,Italy,Europe,False`
- **NEObjects.txt** (storico degli ultimi 20 anni, non sta in memoria, una riga per NEO):
  `NEOID,Dimension,MaterialStrength,alreadyFallen`
  Dimension e MaterialStrength sono valori numerici da 1 a 10. alreadyFallen: `True` se
  l'oggetto è già caduto, `False` altrimenti.
  e.g. `NEO301,7,9,True`
- **Observations.txt** (più di 10.000.000.000 osservazioni, non sta in memoria):
  `NEOID,ObservatoryID,ObsDateTime,EclipticLat,EclipticLon,EstimatedDistance`
  e.g. `NEO301,OB202,2023-07-15 04:30:00,38.9072,-77.0370,1.4`
  Lo stesso osservatorio può osservare più volte lo stesso NEO (timestamp diversi), lo stesso
  NEO può essere osservato da più osservatori contemporaneamente, e un osservatorio può
  osservare più NEO contemporaneamente.

  Nota: la traccia descrive il formato della data come `YYYY-MM-DD\tHH:MM:SS`, ma l'esempio ha
  uno spazio tra data e ora. I dati di prova seguono l'esempio.

## Exercise 2 - Spark and RDDs (19 points)

Una sola applicazione, con RDD oppure Spark SQL. Argomenti: Observatories.txt, NEObjects.txt,
Observations.txt e due cartelle di output (punti 1 e 2).

1. **Number of observations for the Most Relevant NEOs from 2023.** Considering only the
   observations starting from 2023, calculate the number of observations associated with the
   Most Relevant NEOs. The Most Relevant NEOs are the NEOs that
   (i) have not already fallen and
   (ii) have a dimension exceeding the average dimension, considering all the registered NEOs
   in NEObjects.txt.
   Sort the result by number of observations in descending order. Consider only the Most
   Relevant NEOs observed at least one time starting from 2023. Output line:

   `NEOID,Number of observations starting from 2023`

2. **The Most Relevant NEOs observed by few observatories starting from 2023.** Consider only
   the Most Relevant NEOs observed by less than 10 unique observatories starting from 2023.
   For each of them store its NEOID and the ObservatoryIDs of the unique observatories that
   observed it starting from 2023 (one pair per output line). For each of the selected Most
   Relevant NEOs never observed starting from 2023, store the pair (NEOID, "NONE"). Output line:

   `NEOID,ObservatoryID`

- You do not need to write imports. Focus on the content of the main method.
- `sc` and `spark` have been already set.
- Only if you use Spark SQL, suppose the first line of all files contains the header.
  With RDDs there are no header lines.

## Dati di prova (Observatories.txt, NEObjects.txt, Observations.txt in questa cartella)

Piccoli file inventati per provare il codice, non fanno parte della traccia.
Sono senza intestazione (versione RDD).
