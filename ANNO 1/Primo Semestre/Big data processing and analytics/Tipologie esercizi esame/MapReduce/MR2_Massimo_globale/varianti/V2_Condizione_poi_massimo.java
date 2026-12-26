package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;

/*
 * VARIANTE V2 - prima una CONDIZIONE sul gruppo (come MR1), poi il MASSIMO  (appello 2026-06-23)
 *
 * Traccia: il prodotto SENZA acquisti nel 2019 e con il MASSIMO numero di acquisti nel 2020;
 * a parita' il primo in ordine lessicografico. Output: PID,acquisti2020.
 * Purchases.txt: ...,CID,PID,Timestamp(YYYY/MM/DD...)  (PID = fields[2], Timestamp = fields[3])
 *
 * Job 1: MR2V2Mapper1 + MR2V2Reducer1 (condizione + massimo locale), N reducer
 * Job 2: identico a MapperBigData2 / ReducerBigData2 del progetto (massimo globale), 1 reducer
 */
class MR2V2Mapper1 extends Mapper<LongWritable, Text, Text, IntWritable> {

    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {
        String[] fields = value.toString().split(",");
        String pid = fields[2];
        String year = fields[3].substring(0, 4);

        if (year.equals("2019") || year.equals("2020"))   // filtro: solo gli anni che servono
            context.write(new Text(pid), new IntWritable(Integer.parseInt(year)));
    }
}

class MR2V2Reducer1 extends Reducer<Text, IntWritable, Text, IntWritable> {

    private String bestPid;
    private int bestCount;

    protected void setup(Context context) {
        bestPid = null;
        bestCount = -1;
    }

    protected void reduce(Text key, Iterable<IntWritable> values, Context context)
            throws IOException, InterruptedException {
        int n2019 = 0, n2020 = 0;
        for (IntWritable v : values) {
            if (v.get() == 2019) n2019++;
            else n2020++;
        }

        // 1) condizione del gruppo   2) massimo locale con tie-break
        if (n2019 == 0 && n2020 > 0) {
            String pid = key.toString();
            if (n2020 > bestCount || (n2020 == bestCount && pid.compareTo(bestPid) < 0)) {
                bestCount = n2020;
                bestPid = pid;
            }
        }
    }

    protected void cleanup(Context context) throws IOException, InterruptedException {
        if (bestPid != null)
            context.write(new Text(bestPid), new IntWritable(bestCount));
    }
}
