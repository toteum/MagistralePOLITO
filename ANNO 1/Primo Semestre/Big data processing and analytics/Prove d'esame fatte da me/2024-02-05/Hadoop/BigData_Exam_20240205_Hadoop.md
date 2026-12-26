# BigData Exam 20240205 - Hadoop

## Part I - Domande a risposta multipla (2 + 2 punti)

Testo in `Esami/2024-02-05/BigData_Exam_2024-02-05.pdf`, domande 1 e 2.

1. Risposta: a
   Motivazione: ho risposto la a, perché il reduce viene invocato per chiavi distinte, tra i due file si di duplicano solo tokio e Delhi. quindi ho fatto la somma delle linee dei due file (che è 16 - 2) ed esce 14, proprio la somma del content della risposta a
2. Risposta: b
   Motivazione: perché viene eseguita un azione dove c'è un .count e in +totalrobots

## Input

**Observatories.txt** (input dell'esercizio MapReduce)
- File testuale grande (più di 100.000.000 osservatori, inclusi quelli amatoriali privati):
  non può stare in una variabile Java in memoria. Una riga per osservatorio.
- Formato: `ObservatoryID,Name,Lat,Lon,Country,Continent,Amateur`
  - ObservatoryID: identificativo unico
  - Lat, Lon: coordinate dell'osservatorio
  - Country, Continent: paese e continente in cui si trova
  - Amateur: stringa `True` (amatoriale) oppure `False`
- Esempio: `OB202,Galileo Observatory,41.9028,12.4964,Italy,Europe,False`

(Gli altri file, NEObjects.txt e Observations.txt, servono solo per l'esercizio Spark.)

## Exercise 1 – MapReduce and Hadoop (8 points)

### Exercise 1.1
**Countries with the highest number of amateur observatories.** Si considerano solo gli
osservatori amatoriali e, per ogni paese, se ne calcola il numero. Si trova poi il paese con il
numero più alto e lo si salva nella cartella di output. Se più paesi hanno lo stesso numero
massimo, si ordinano i paesi in ordine alfabetico e si sceglie il primo.
Output: la coppia (Country, numero di osservatori amatoriali in quel paese).

- Input: Observatories.txt (già impostato). Cartella di output già impostata.
- Scrivere solo Mapper e Reducer (map/reduce, setup e cleanup se servono). Niente Driver.
- Se l'applicazione usa due job, indicare quali metodi appartengono al primo e quali al secondo.
- Per eventuali classi personalizzate indicare nome, attributi (tipo e nome) e metodi
  personalizzati (es. toString()); get e set si danno per scontati.

### Exercise 1.2 - Numero di istanze del reducer - Job 1
(a) 0  (b) esattamente 1  (c) qualsiasi numero >= 1

### Exercise 1.3 - Numero di istanze del reducer - Job 2
(a) Serve un solo job  (b) 0  (c) esattamente 1  (d) qualsiasi numero >= 1

## Le mie risposte

- Numero di job:
- 1.2: c
- 1.3: c
- Motivazione: il primo job può essere parallelizzato con più reducer. per fare il top locale. Invece il secondo job dovendo fare il top globale ha bisogno di un solo reducer. anche se nel driver ne fossero impostati più di uno, l'output sarebbe solo di un reducer e gli altri sarebbero vuoti. perché la chiave è unica (nullwritable)
