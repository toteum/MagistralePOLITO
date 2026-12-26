# Analisi delle prove d'esame (19 appelli, 2022-2026)

Fonti: cartella `Esami/` (tracce PDF, soluzioni Java/notebook) e documenti del progetto (appelli 2026).

## La logica si ripete per tipologia?

- **MapReduce: si', quasi alla lettera.** 4 schemi (MR1-MR4) coprono tutti i 19 esercizi. Cambiano
  il dominio, i filtri e il tie-break, non la struttura dei job. Le soluzioni ufficiali usano sempre
  le stesse scelte di job e reducer per lo stesso schema.
- **Spark: solo in parte.** Le Part non si ripetono come blocco unico: ognuna combina 2-3 mattoni
  ricorrenti (SP1-SP9), e la Part 2 aggiunge quasi sempre una trappola diversa (pareggi, zeri,
  "NONE", distinti, "al massimo N anche 0"). Conviene riconoscere i mattoni e comporli, non
  cercare "l'esercizio uguale".
- **Tendenza recente:** dal 2024 lo Spark si puo' fare con RDD **o** Spark SQL/DataFrame (con
  l'intestazione nei file se si usa SQL). In MapReduce compaiono piu' spesso le frasi sulla memoria
  ("cannot be stored in a Java variable" / "can be considered small") che separano MR3 da MR4.

## Tabella per appello

| Appello | MapReduce | Spark Part 1 | Spark Part 2 |
|---|---|---|---|
| 2022-02-02 | MR1 +1/-1 (aziende con piu' app Game gratuite) | SP2 + SP8 (install > remove in tutti i 12 mesi) + join nome | SP2 prima/dopo + SP6 + SP3 (app con max nuovi utenti, pareggi) |
| 2022-02-21 | MR2 (primo anno con max acquisti) | SP2 (>= 10K nel 2020 e nel 2021) | SP6 + SP7 complemento (almeno 2 mesi con < 10 clienti distinti) |
| 2022-07-04 | MR2 (SO con max patch, tie alfabetico) | SP1 + join (patch applicate il giorno del rilascio >= 100 server) | SP6 + SP7 (mesi senza patch per server, anche 12) |
| 2022-09-06 | MR1 (giorni con kWh > 1000: 2021 > 2020) | SP3 (date con >= 90% dei data center) | SP9 + SP3 (continente con max media E max numero) |
| 2023-02-02 | MR2 (citta' con piu' case piccole) | SP1 + SP7 (paesi mai associati a case "alte") | SP1 due livelli + SP7 (country,0) |
| 2023-02-15 | MR3 (media case per citta' per paese) | SP2 trimestri (>= 3 trimestri in crescita) | SP2 anno su anno + SP7 (citta' con al massimo 2 case in calo) |
| 2023-06-21 | MR2 (meeting con piu' partecipanti, tie ultimo MID) | SP9 (avg/max/min durata) + semi-join Business | SP9 fasce + SP7 (meeting senza inviti = small) |
| 2023-09-21 | MR3 (stagioni lunghe/corte per serie) | SP9 media di un conteggio (episodi per stagione) | SP8 + SP6 (clienti che hanno visto ogni stagione) |
| 2024-02-05 | MR2 (paese con piu' osservatori amatoriali) | SP3 media globale + SP1 + SP5 (ordinamento decrescente) | SP6 + SP7 ("NONE") |
| 2024-02-19 | MR3 (utenti con >= 50 item distinti, non in memoria) | SP2 + SP3 (max 2022 o max 2023) | SP6 + SP4 + SP7 (item con max utenti per categoria, NoPurchases) |
| 2024-06-20 | MR1 Writable (nessuna offerta accettata e > 10 rifiutate) | SP9 media + SP5 (top 3 paesi) | SP4 (titolo piu' popolare per paese, pareggi) |
| 2024-09-12 | MR2 tutti i pari merito (categorie con piu' prodotti) | SP2 (vendite 2021 < 2019) | SP4 (prodotto/i piu' venduto/i per anno) |
| 2025-02-04 | MR1 "100%" (paesi con tutti utenti free) | SP1 due livelli (> 15 meeting con troppi potenziali partecipanti) | SP6 + SP7 + SP1 (meeting con < 2 partecipanti distinti e > 10 potenziali) |
| 2025-02-21 | MR1 (citta' francesi Premium > Standard) | SP1 (serie lunghe per genere) | SP4 (serie piu' lunga iniziata da ogni utente) |
| 2025-06-12 | MR4 HashMap (classe energetica piu' frequente per citta', anno) | SP1 join storico/previsione (errore > 20%) | SP4 (picco per anno) + conteggio |
| 2026-01-27 | MR4 (paesi con > 10000 POI e <= 2 categorie) | SP3 (turista/i con max visite in Italia) | SP6 + SP7 (categorie distinte, CodT,0) |
| 2026-02-10 | MR3 (>= 10 POI con >= 500 check-in) | SP5 (top-10 utenti italiani) | SP1 due livelli + SP7 (0 check-in sul social B) |
| 2026-06-23 | MR2 con condizione (nessun acquisto 2019, max 2020) | SP6 + SP3 (max prodotti diversi, pareggi) | SP4 + distinct (clienti con il max acquisti per almeno un prodotto) |
| 2026-09-10 | MR4 HashSet (compagnie distinte per aeroporto) | SP9 + SP1 (>= 1M biglietti e media > 250) | SP2 con zeri + SP6 (voli distinti) |

**Frequenze.** MapReduce: MR2 7, MR1 5, MR3 4, MR4 3. Spark (Part in cui compare il mattone, su 38):
SP6 distinti 11, SP7 assenti 11, SP1 10, SP2 8, SP3 7, SP4 6, SP9 5, SP5 3, SP8 3.
SP7 compare quasi solo nelle **Part 2** (10 Part 2 su 19): quando leggi la Part 2, cerca subito
la frase sugli zeri / "NONE" / "never".

## Errori trovati nelle soluzioni ufficiali

| Appello | File | Problema | Correzione |
|---|---|---|---|
| 2022-02-21 | Spark SQL Part 1 | `> 10000` ma la traccia dice "at least 10K" | `>= 10000` (la versione RDD e' giusta) |
| 2022-09-06 | Mapper Hadoop | `pwrCons >= 1000` ma la traccia dice "kWh **greater than** 1000" | `> 1000` |
| 2022-09-06 | Spark Part 1 | soglia `int(count * 0.9)`: il troncamento abbassa la soglia (es. 15 data center -> 13 invece di 13.5) | confrontare con `0.9 * count` (float) |
| 2023-02-02 | Driver Hadoop | job 2 con `setNumReduceTasks(0)`: il Reducer 2 non viene eseguito e l'output contiene tutte le citta' | `setNumReduceTasks(1)` |
| 2023-02-02 | Spark Part 2 (RDD e SQL) | `> 500` ma la traccia dice "at least 500 houses" | `>= 500` |
| 2023-02-02 | Spark v1 Part 2 | `countryOneMorehighPwrConsCity.collect()` inutile | eliminare |
| 2024-02-05 | Reducer 1 Hadoop | `cleanup` scrive `maxCountry` senza controllare `null` (reducer senza chiavi -> eccezione) | `if (maxCountry != null)` |
| 2024-02-05 | Spark Part 2 | scrive `"None"`, la traccia chiede `"NONE"` | `"NONE"` |
| 2024-02-19 | Mapper 1 Hadoop | filtro `<= "2023/12/21"` invece di `"2023/12/31"` (perde gli ultimi 10 giorni) | `"2023/12/31"` |
| 2024-02-19 | Spark Part 2 | `itemDistinctUsersPurchases.collect()` inutile | eliminare |
| 2024-06-20 | Reducer Hadoop | `sumRejected > 2` ma la traccia dice "more than 10" | `> 10` |
| 2024-06-20 | Spark Part 2 | `countryMaxNumContracts.collect()` inutile | eliminare |
| 2024-09-12 | Spark | diversi `collect()` di controllo (anche su RDD grandi) | eliminare |
| 2025-02-04 | Spark | `res1.collect()`, `res2.collect()` prima di salvare | eliminare |
| 2025-06-12 | Spark Part 1 | calcola `filteredHistoricalRDD` (senza consumi a 0) ma poi usa `historicalRDD`: divisione per zero | usare l'RDD filtrato nel join |
| 2026-02-10 | Mapper 2 / Reducer 1 Hadoop | tipi dichiarati diversi da quelli scritti (`Text` vs `IntWritable`, `NullWritable` vs `IntWritable`): non compila | allineare generici e `context.write` |
| 2026-06-23 | Spark Part 1-2 | `res1RDD.collect()`, `res2RDD.collect()` prima di salvare | eliminare |

I `collect()` "di controllo" sono resti dei notebook usati per scrivere le soluzioni; all'esame
sono azioni inutili sul driver (e con file grandi possono far fallire il programma).
