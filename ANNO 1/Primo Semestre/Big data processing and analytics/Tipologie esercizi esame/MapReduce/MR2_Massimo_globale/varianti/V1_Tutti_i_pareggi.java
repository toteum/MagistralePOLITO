package it.polito.bigdata;

import java.io.IOException;
import java.util.ArrayList;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/*
 * VARIANTE V1 - restituire TUTTE le chiavi che hanno il massimo  (appello 2024-09-12)
 * "outputs only the Categories with the largest number of products" (piu' di una se a pari merito)
 *
 * Job 1: mapper (Category,1) come in MapperBigData1; reducer = MR2V1Reducer1 (lista dei pari merito locali)
 * Job 2: mapper come MapperBigData2;              reducer = MR2V1Reducer2 (lista dei pari merito globali)
 *
 * La lista contiene solo le chiavi a pari merito: in pratica e' piccola. Se la traccia
 * dice che le chiavi distinte sono poche ("can fit in main memory") e' sicuramente lecito.
 */
class MR2V1Reducer1 extends Reducer<Text, IntWritable, Text, IntWritable> {

    private ArrayList<String> bestKeys;
    private int bestCount;

    protected void setup(Context context) {
        bestKeys = new ArrayList<String>();
        bestCount = -1;
    }

    protected void reduce(Text key, Iterable<IntWritable> values, Context context)
            throws IOException, InterruptedException {
        int count = 0;
        for (IntWritable v : values)
            count += v.get();

        if (count > bestCount) {          // nuovo massimo: svuoto la lista
            bestCount = count;
            bestKeys.clear();
            bestKeys.add(key.toString());
        } else if (count == bestCount) {  // pari merito: aggiungo
            bestKeys.add(key.toString());
        }
    }

    protected void cleanup(Context context) throws IOException, InterruptedException {
        for (String k : bestKeys)
            context.write(new Text(k), new IntWritable(bestCount));
    }
}

class MR2V1Reducer2 extends Reducer<NullWritable, Text, Text, IntWritable> {

    protected void reduce(NullWritable key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {
        ArrayList<String> bestKeys = new ArrayList<String>();
        int bestCount = -1;

        for (Text v : values) {
            String[] f = v.toString().split(",");
            int count = Integer.parseInt(f[1]);
            if (count > bestCount) {
                bestCount = count;
                bestKeys.clear();
                bestKeys.add(f[0]);
            } else if (count == bestCount) {
                bestKeys.add(f[0]);
            }
        }
        for (String k : bestKeys)
            context.write(new Text(k), new IntWritable(bestCount));
    }
}
