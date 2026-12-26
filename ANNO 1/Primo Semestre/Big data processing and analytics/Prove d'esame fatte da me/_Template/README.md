# Template prova d'esame - Big Data

Riproduce l'ambiente dell'esame (VS Code, due workspace separati).

## Come usarlo
1. Copia `_Template` e rinomina la copia con la data dell'esame (es. `2026-01-27`).
2. Rinomina i due `.md` con la data e incollaci la traccia.
3. Hadoop: scrivi solo Mapper/Reducer in `Hadoop/src/it/polito/bigdata/`
   (se basta un job, ignora MapperBigData2/ReducerBigData2).
4. Spark: in `Spark/main.py` cambia nomi e percorsi dei file di input come da traccia,
   poi scrivi Part 1 e Part 2.

## Uguale all'esame
- Hadoop: package `it.polito.bigdata`, MapperBigData1/2 e ReducerBigData1/2
  con setup/map(reduce)/cleanup, tipi da adattare.
- Spark: `main.py` con `spark` e `sc` già creati, file letti con `sc.textFile`,
  `output_path1`/`output_path2`, sezioni `# Part 1` e `# Part 2`.

## Aggiunto solo per esercitarsi (all'esame NON c'è)
- `DriverBigData.java` + `.vscode/launch.json`: per eseguire i job in locale
  (input in `Hadoop/data/input.txt`).
- `lib/`: jar di Hadoop presi dal Lab3, così VS Code compila senza errori.
- Per Spark in locale serve `pyspark`; `/output1` e `/output2` sono percorsi
  assoluti: per i test cambiali in `output1`/`output2`.
