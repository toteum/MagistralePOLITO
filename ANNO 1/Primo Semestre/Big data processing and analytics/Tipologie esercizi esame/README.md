# Tipologie esercizi d'esame - Big Data

Materiale da usare durante l'esame (open book).

| File / cartella | Cosa contiene |
|---|---|
| `00_SCHEMA_RICONOSCIMENTO.md` (+ `.pdf` da stampare) | Da aprire per primo: dalla traccia alla tipologia, checklist finale |
| `01_ANALISI_PROVE.md` | Tipologie di ogni appello 2022-2026 ed errori nelle soluzioni ufficiali |
| `MapReduce/MR1..MR4` | Progetti VS Code (stessa struttura dell'esame: `MapperBigData1/2`, `ReducerBigData1/2`) con README, varianti e dati di prova |
| `Spark/SP1..SP9` | Un "mattone" per cartella: `main_rdd.py`, `main_df.py`, README, output atteso |
| `Spark/data` | Dataset di prova condiviso da tutti i progetti Spark |

## Provare il codice in locale
- **MapReduce:** apri la cartella del progetto in VS Code (come il `_Template`) e lancia
  "DriverBigData (test locale)". Il Driver serve solo per i test: all'esame non va scritto.
  Gli output finiscono in `output1/` (e `output2/` per i progetti a 2 job): cancellali prima di rieseguire.
- **Spark:** `cd Spark/SPx_...` e poi `python main_rdd.py` / `python main_df.py` (serve `pyspark`).
  I percorsi di output sono relativi (`output1`); all'esame sono `/output1` e `/output2`.

Tutto il codice (varianti comprese) e' stato compilato contro le librerie Hadoop dell'esame (cdh 2.6);
ogni progetto e' stato eseguito sui
dati di prova: gli output coincidono con `expected_output.txt`.
