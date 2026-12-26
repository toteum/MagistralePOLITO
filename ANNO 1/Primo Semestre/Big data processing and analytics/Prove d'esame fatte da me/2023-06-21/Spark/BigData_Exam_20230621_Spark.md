# BigData Exam 20230621 - Spark

## Input data

- **Users.txt** (più di 200.000.000 utenti, non sta in memoria): `UID,Name,Surname,DateOfBirth,PricingPlan`
  DateOfBirth nel formato YYYY/MM/DD. PricingPlan: free, business, ecc.
  e.g. `User1000,Mario,Rossi,1988/06/01,Business`
- **Meetings.txt** (più di 1.000.000.000 meeting, non sta in memoria): `MID,Title,StartTime,Duration,OrganizerUID`
  StartTime nel formato YYYY/MM/DD-HH:MM:SS, Duration in minuti, OrganizerUID = utente che ha organizzato il meeting.
  e.g. `MID1034,Polito project kick-off,2023/02/07-20:40:00,90,User1000`
- **Invitations.txt** (ultimi 10 anni, grande): `MID,UID,Accepted`
  Accepted: `Yes`, `No` oppure `Unknown`.
  e.g. `MID1034,User1000,Yes`
  Lo stesso utente può essere invitato a molti meeting e ogni meeting può avere molti invitati.
  Ogni combinazione (MID, UID) compare al massimo una volta.

## Exercise 2 - Spark and RDDs (19 points)

One single application. Five arguments: Users.txt, Meetings.txt, Invitations.txt, and two
output folders "outPart1/" and "outPart2/".

1. **Statistics on the duration of the meetings considering only the meetings organized by
   users with a Business pricing plan.** Consider only the users with a Business pricing plan
   (PricingPlan="Business") who organized at least one meeting. For each of them compute
   (i) the average duration, (ii) the maximum duration and (iii) the minimum duration of the
   meetings he/she organized. Store one output line per user in the first HDFS output folder:

   `UID,average duration,maximum duration,minimum duration`

2. **Distribution of the number of invitations per meeting considering the users with a
   Business pricing plan.** Again, consider only the users with a Business pricing plan who
   organized at least one meeting. For each of them compute the number of large, medium and
   small meetings he/she organized:
   - large: more than 20 invitations
   - medium: between 20 and 5 invitations
   - small: fewer than 5 invitations

   Store in the second HDFS output folder one line per user:

   `UID,#large,#medium,#small`

   Note. There are meetings without invitations. A meeting without invitations is
   considered a small meeting.

   Example. Suppose there are only two Business users, UID1 and UID2.
   UID1 organized: one meeting with 15 invitations, two meetings with 16 invitations,
   one meeting with 25 invitations, one meeting with 2 invitations → 1 large, 3 medium, 1 small.
   UID2 organized: two meetings with 23 invitations, one meeting with 4 invitations,
   one meeting without invitations → 2 large, 0 medium, 2 small.
   Output:
   ```
   UID1,1,3,1
   UID2,2,0,2
   ```

- You do not need to report imports. Focus on the content of the main method.
- `sc` and `spark` have been already set.

## Dati di prova (Users.txt, Meetings.txt, Invitations.txt in questa cartella)

Piccoli file inventati per provare il codice, non fanno parte della traccia.
Contengono il caso dell'esempio (UID1, UID2) più alcuni casi limite.
