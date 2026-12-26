package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * MR3 - Job 1, Reducer: una COPPIA (utente, POI) alla volta.
 * Se la coppia soddisfa la soglia, emette (utente, 1): "questo utente ha UN POI buono".
 * Numero di reducer: QUALSIASI >= 1.
 */
class ReducerBigData1 extends Reducer<
                Text,           // Input key type   ("CodU,POIID")
                IntWritable,    // Input value type (1)
                Text,           // Output key type  (CodU)
                IntWritable> {  // Output value type (1)

    // Valori ridotti per il file di prova: nella traccia 2026-02-10 sono 500 (check-in) e 10 (POI)
    static final int MIN_CHECKINS = 3;

    @Override
    protected void reduce(
            Text key,
            Iterable<IntWritable> values,
            Context context) throws IOException, InterruptedException {

        int count = 0;
        for (IntWritable v : values)
            count += v.get();

        if (count >= MIN_CHECKINS) {                   // "at least"
            String codU = key.toString().split(",")[0];
            context.write(new Text(codU), new IntWritable(1));
        }
    }
}
