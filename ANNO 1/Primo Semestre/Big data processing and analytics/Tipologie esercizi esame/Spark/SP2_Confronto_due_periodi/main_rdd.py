# SP2 - CONFRONTO TRA DUE PERIODI / DUE CATEGORIE  (versione RDD)
# Trucco: un solo passaggio con valore = tupla di contatori (n_A, n_B), poi reduceByKey somma
# componente per componente e filter confronta. NIENTE join tra due RDD (uno per anno).
# Visto in: 2022-02-02 P1, 2022-02-21 P1, 2023-02-15 P1, 2024-02-19 P1, 2024-09-12 P1, 2026-09-10 P2
#           (e in MapReduce: 2022-09-06, 2025-02-21)
import pyspark
from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

purchases_path = '../data/Purchases.txt'   # Timestamp,CID,PID,Price
purchases_rdd = sc.textFile(purchases_path)

output_path1 = 'output1'
output_path2 = 'output2'

# Filtro UNA volta sui due anni che servono e riuso (cache: lo uso in entrambe le parti)
purchases2324 = purchases_rdd \
    .filter(lambda line: line.startswith('2023/') or line.startswith('2024/')) \
    .cache()

# ---------------------------------------------------------------------------
# Part 1 - Prodotti con PIU' acquisti nel 2024 che nel 2023 (anche 0 nel 2023).
#          Output: PID,n2024,n2023
# ---------------------------------------------------------------------------
def pid_counters(line):
    fields = line.split(',')
    pid = fields[2]
    if fields[0].startswith('2024'):
        return (pid, (1, 0))      # (n2024, n2023)
    else:
        return (pid, (0, 1))

res1 = purchases2324.map(pid_counters) \
    .reduceByKey(lambda a, b: (a[0] + b[0], a[1] + b[1])) \
    .filter(lambda p: p[1][0] > p[1][1])
# Un prodotto mai venduto nel 2023 ha n2023 = 0 AUTOMATICAMENTE: nessun join necessario.
# Un prodotto mai venduto in nessuno dei due anni NON compare (ed e' giusto: 0 > 0 e' falso).

res1.map(lambda p: p[0] + ',' + str(p[1][0]) + ',' + str(p[1][1])).saveAsTextFile(output_path1)

# ---------------------------------------------------------------------------
# Part 2 - Clienti con ALMENO 2 acquisti nel 2023 E ALMENO 2 nel 2024 (entrambe le condizioni).
#          Output: CID
# ---------------------------------------------------------------------------
def cid_counters(line):
    fields = line.split(',')
    return (fields[1], (1, 0) if fields[0].startswith('2023') else (0, 1))   # (n2023, n2024)

res2 = purchases2324.map(cid_counters) \
    .reduceByKey(lambda a, b: (a[0] + b[0], a[1] + b[1])) \
    .filter(lambda p: p[1][0] >= 2 and p[1][1] >= 2) \
    .keys()

res2.saveAsTextFile(output_path2)

# VARIANTI
# - "in ognuno dei 12 mesi #install > #remove" (2022-02-02): chiave (app, mese), valore +1/-1,
#   reduceByKey, filter > 0, poi chiave app -> conta i mesi -> filter == 12 (vedi SP8).
# - trimestri (2023-02-15): chiave ((casa, trimestre), anno) -> confronto trimestre per trimestre,
#   poi si contano i trimestri "in crescita" per casa.  trimestre = (mese - 1) // 3
# - anno su anno consecutivo (2023-02-15 P2): emetti ((casa, anno), +cons) e ((casa, anno+1), -cons);
#   dopo reduceByKey un valore < 0 con 2 contributi = calo rispetto all'anno precedente.
