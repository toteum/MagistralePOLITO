package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * MR2 - Job 2, Reducer: sceglie il MASSIMO GLOBALE fra i massimi locali.
 * Numero di reducer del job 2: ESATTAMENTE 1 (c'e' una sola chiave, NullWritable).
 * Riceve poche righe (una per reducer del job 1), quindi e' leggero.
 */
class ReducerBigData2 extends Reducer<
                NullWritable,   // Input key type
                Text,           // Input value type ("citta',conteggio")
                Text,           // Output key type  (citta')
                IntWritable> {  // Output value type (conteggio)

    @Override
    protected void reduce(
            NullWritable key,
            Iterable<Text> values,
            Context context) throws IOException, InterruptedException {

        String bestCity = null;
        int bestCount = -1;

        for (Text v : values) {
            String[] fields = v.toString().split(",");
            String city = fields[0];
            int count = Integer.parseInt(fields[1]);

            // STESSO tie-break del reducer 1
            if (count > bestCount || (count == bestCount && city.compareTo(bestCity) < 0)) {
                bestCount = count;
                bestCity = city;
            }
        }

        if (bestCity != null)
            context.write(new Text(bestCity), new IntWritable(bestCount));
        // Se la traccia chiede solo la citta': output (Text, NullWritable)
    }
}
