# Schema di riconoscimento - Big Data, esercizi 1 (MapReduce) e 2 (Spark)

Ricavato da 19 appelli (feb 2022 - set 2026). Dettagli per appello in `01_ANALISI_PROVE.md`.

**Come si usa:** 1) sottolinea nella traccia filtri, chiave dell'output, soglie e "trappole"
(pareggi, zeri, distinti, memoria); 2) trova la riga nelle tabelle qui sotto; 3) apri la cartella
indicata e adatta il codice.

---

## 1. MapReduce (esercizio 1, 8 punti): 4 schemi coprono tutti i 19 appelli

```
La traccia chiede UN vincitore / IL massimo / "the first/last in alphabetical order"?
 |-- SI --> MR2  Massimo globale ............................ 2 job  (any>=1 , exactly 1)
 |
 NO: si selezionano gruppi indipendenti tra loro
 |
 |-- serve sapere QUALI valori distinti ha il gruppo (o quale e' il piu' frequente)
 |   E la traccia dice che sono POCHI ("small", "can be stored", "at most 500")?
 |      --> MR4  Insieme piccolo in memoria (HashSet/HashMap) ... 1 job  (any>=1)
 |
 |-- la condizione si calcola su SOTTOGRUPPI (coppie) e poi sull'entita'
 |   ("at least 10 POIs where at least 500 check-ins", "average per city in each country",
 |    "distinct items" + "cannot be stored in a Java variable")?
 |      --> MR3  Due livelli di aggregazione ..................... 2 job  (any>=1 , any>=1)
 |
 |-- altrimenti: "more A than B", "100% / all", "no ... and more than N"
        --> MR1  Condizione sul gruppo ........................... 1 job  (any>=1)
```

| Tipo | Parole chiave | Mapper -> Reducer | Domande 1.2 / 1.3 | Appelli |
|---|---|---|---|---|
| **MR1** Condizione sul gruppo | more A than B, all/100%, no X and > N | `(gruppo, etichetta / +-1 / Writable)` -> contatori + `if` | (c) any>=1 / (a) single job | 22-02-02, 22-09-06, 24-06-20, 25-02-04, 25-02-21 |
| **MR2** Massimo globale | the highest/maximum, if more than one ... first/last | J1: `(k,1)` -> somma + max locale in `cleanup`; J2: `(Null, "k,n")` -> max globale | (c) any>=1 / (c) exactly 1 | 22-02-21, 22-07-04, 23-02-02, 23-06-21, 24-02-05, 24-09-12, 26-06-23 |
| **MR3** Due livelli | at least N X where at least M; distinct + cannot be stored; average per | J1: chiave coppia -> soglia -> `(entita',1)`; J2: entita' -> soglia | (c) any>=1 / (d) any>=1 | 23-02-15, 23-09-21, 24-02-19, 26-02-10 |
| **MR4** Insieme piccolo | most frequent; at most K categories; number of distinct ... can be stored | `(gruppo, valore)` -> contatore + HashSet/HashMap locale | (c) any>=1 / (a) single job | 25-06-12, 26-01-27, 26-09-10 |

**Promemoria MapReduce**

- Il mapper del job 2 legge l'output del job 1 come `(Text, Text)` (KeyValueTextInputFormat: chiave e valore separati dal TAB).
- Chiave unica per far vedere tutto a un reducer: `NullWritable.get()` -> serve **exactly 1** reducer.
- Valori multipli: stringa `"a,b"` + `split(",")`, oppure classe `Writable` (dichiarare nome, attributi, `toString`).
- Combiner solo se l'operazione e' sommabile e il reducer non conta il numero di valori.
- Nel reducer non si mettono i valori in una lista, a meno che la traccia dica che stanno in memoria.
- Le lettere delle domande 1.2/1.3 sono quelle delle tracce 2022-2026 (1.2: a=0, b=exactly 1, c=any; 1.3: a=single job, b=0, c=exactly 1, d=any): ricontrollale sulla traccia.

---

## 2. Spark (esercizio 2, 19 punti): ogni Part = 2-3 "mattoni" combinati

A differenza di MapReduce, le Part di Spark **non** si ripetono identiche: si ripetono i mattoni.
Ogni Part e' quasi sempre: **filtro** (anno, paese, tipo) -> **mattone principale** -> **trappola**
(pareggi / zeri / distinti).

| Se nella traccia leggi... | Mattone | Cartella |
|---|---|---|
| at least / more than N, compute for each X the number/sum; only Italian/Business/comedy (altro file) | Aggregazione + soglia (+ semi-join) | `Spark/SP1` |
| more in 2024 than in 2023; decreased; at least N in A **and** in B; install vs remove | Confronto tra due periodi: tupla `(nA, nB)` | `Spark/SP2` |
| the maximum ... **all** the X associated with the maximum; above the **average**; **90% of** all | Valore globale (azione `max/mean/count`) + filter | `Spark/SP3` |
| **for each** category/year/user, the X with the highest ... | Massimo per gruppo: max per gruppo + join | `Spark/SP4` |
| top 3, top-10, sort by ... descending | Top-K / sortBy | `Spark/SP5` |
| distinct, different, unique; "the same user can ... multiple times" | Conteggio distinti: `distinct()` sulla coppia | `Spark/SP6` |
| also ... with 0; "country,0"; "NONE"; never; without; at most N (between 0 and N) | Includere gli assenti: leftOuterJoin / subtractByKey | `Spark/SP7` |
| in all the 12 months; each season; every product | Per ogni / in tutti: conta distinti == totale | `Spark/SP8` |
| average, maximum and minimum; large/medium/small | Statistiche (tupla) e fasce | `Spark/SP9` |

**Esempio di composizione** (2024-02-19 Part 2): "per ogni categoria gli item acquistati dal massimo
numero di utenti **unici** nel 2022-2023; **NoPurchases** per le categorie senza acquisti"
= filtro anni + **SP6** (distinti) + **SP4** (massimo per gruppo) + **SP7** (assenti).

**Promemoria Spark**

- Filtra **prima** di join e shuffle; `cache()` su ogni RDD usato in piu' azioni (in Part 1 e Part 2).
- `reduceByKey`, non `groupByKey`, per contare/sommare.
- Azioni sul driver: solo per **un numero** (max, count, mean) o per **k** elementi (top). Mai `collect()` "per vedere".
- Output: `map(lambda p: p[0] + ',' + str(p[1]))` prima di `saveAsTextFile`, altrimenti esce `('C1', 3)`.
- Con Spark SQL / DataFrame la traccia dice che i file **hanno l'intestazione**; con le RDD no.

---

## 3. Checklist prima di consegnare (gli errori che tolgono punti)

1. **Date:** anno e limiti giusti (`"2023/12/31"`, non `"2023/12/21"`); formato `/` o `-`; estremi inclusi?
2. **Soglie:** `>` ("more than", "greater than") vs `>=` ("at least"); percentuali senza `int()`.
3. **Duplicati:** la traccia dice "distinct"/"unique" o che la stessa azione puo' ripetersi? -> `distinct()` sulla coppia giusta.
4. **Pareggi:** "all the ... associated with the maximum" -> `== max`, non `top(1)`. MapReduce: tie-break uguale nei due reducer.
5. **Assenti:** l'output deve contenere anche chi ha 0 / NONE? -> parti dall'anagrafica.
6. **Join:** sto unendo due file grandi? Si puo' filtrare prima o evitare il join (tupla di contatori)?
7. **Memoria (MapReduce):** nel reducer tengo una lista che la traccia dice non stare in memoria?
8. **Numero di reducer:** chiave `NullWritable` -> exactly 1; altrimenti any >= 1.
9. **Formato dell'output:** ordine dei campi, separatore, una riga per entita'.
10. **Tipi Java:** i generici di Mapper/Reducer coincidono con quello che passi a `context.write`?
