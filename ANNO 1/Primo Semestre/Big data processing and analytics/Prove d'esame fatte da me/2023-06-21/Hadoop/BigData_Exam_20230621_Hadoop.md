# BigData Exam 20230621 - Hadoop

## Input

**Invitations.txt** (input dell'esercizio MapReduce)
- File testuale grande (ultimi 10 anni), non può stare in una variabile Java in memoria.
- Una riga ogni volta che qualcuno viene invitato a un meeting.
- Formato: `MID,UID,Accepted`
  - MID: identificativo del meeting a cui l'utente UID è stato invitato
  - Accepted: `Yes`, `No` oppure `Unknown`, a seconda della risposta dell'utente
- Esempio: `MID1034,User1000,Yes` → User1000 è stato invitato a MID1034 e ha accettato.
- Lo stesso utente può essere invitato a molti meeting e ogni meeting può avere molti invitati.
  Ogni combinazione (MID, UID) compare al massimo una volta.

(Gli altri file, Users.txt e Meetings.txt, servono solo per l'esercizio Spark.)

## Exercise 1 – MapReduce and Hadoop (8 points)

### Exercise 1.1
Il meeting con il maggior numero di partecipanti attesi. Il numero di partecipanti attesi
è il numero di utenti che hanno risposto "Yes" all'invito. Se più meeting hanno lo stesso
numero massimo di partecipanti, si sceglie quello con l'ultimo MID in ordine alfabetico.
Nella cartella di output HDFS va salvato il MID del meeting selezionato.

- Input: Invitations.txt (già impostato). Cartella di output già impostata.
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
- Motivazione: nel primo job il primo reducer produce i migliori locali, invece nel secondo job produce il massimo globale, infatti la key di input è nullwritable, anche con più reducer l'ouput del mapper2 sarebbe stato reinderizzato solo ad un reducer

