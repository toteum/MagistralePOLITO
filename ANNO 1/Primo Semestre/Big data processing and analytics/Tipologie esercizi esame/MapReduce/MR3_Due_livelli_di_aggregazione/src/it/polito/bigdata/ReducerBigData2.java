package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * MR3 - Job 2, Reducer: un UTENTE alla volta, conta i suoi POI "buoni".
 * Numero di reducer: QUALSIASI >= 1 (gli utenti sono indipendenti).
 */
class ReducerBigData2 extends Reducer<
                Text,           // Input key type   (CodU)
                IntWritable,    // Input value type (1 per ogni POI buono)
                Text,           // Output key type  (CodU)
                NullWritable> { // Output value type

    // Valore ridotto per il file di prova: nella traccia 2026-02-10 e' 10
    static final int MIN_POIS = 2;

    @Override
    protected void reduce(
            Text key,
            Iterable<IntWritable> values,
            Context context) throws IOException, InterruptedException {

        int numPois = 0;
        for (IntWritable v : values)
            numPois += v.get();

        if (numPois >= MIN_POIS)
            context.write(key, NullWritable.get());
    }
}
