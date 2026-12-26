package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;

/*
 * VARIANTE V1 - CONTEGGIO DI DISTINTI che NON stanno in memoria  (appello 2024-02-19)
 *
 * Traccia: utenti che hanno acquistato almeno 50 item DISTINTI tra il 1/1/2020 e il 31/12/2023.
 * "The list of distinct items purchased by one single user is large and cannot be stored
 *  in a Java variable"  -> NIENTE HashSet nel reducer: si deduplica con lo shuffle.
 * Purchases.txt: SaleTimestamp,UserID,ItemID,SalePrice   (SaleTimestamp = YYYY/MM/DD-HH:MM)
 *
 * Job 1: chiave = "user,item" (la coppia), valore = NullWritable -> lo shuffle elimina i duplicati
 *        reducer: UNA emissione (user, 1) per ogni coppia distinta
 * Job 2: come MapperBigData2 / ReducerBigData2 del progetto, con soglia 50
 * Combiner del job 1: lecito (emette la chiave una volta sola), ma non obbligatorio.
 */
class MR3V1Mapper1 extends Mapper<LongWritable, Text, Text, NullWritable> {

    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {
        String[] fields = value.toString().split(",");
        String date = fields[0].split("-")[0];       // "YYYY/MM/DD"
        String user = fields[1];
        String item = fields[2];

        // Filtro sulle date con confronto tra stringhe (funziona perche' il formato e' YYYY/MM/DD).
        // ATTENZIONE: la soluzione ufficiale scrive "2023/12/21": il limite giusto e' "2023/12/31".
        if (date.compareTo("2020/01/01") >= 0 && date.compareTo("2023/12/31") <= 0)
            context.write(new Text(user + "," + item), NullWritable.get());
    }
}

class MR3V1Reducer1 extends Reducer<Text, NullWritable, Text, IntWritable> {

    protected void reduce(Text key, Iterable<NullWritable> values, Context context)
            throws IOException, InterruptedException {
        // non serve scorrere i valori: la chiave (coppia) arriva una volta sola al reducer
        String user = key.toString().split(",")[0];
        context.write(new Text(user), new IntWritable(1));
    }
}
