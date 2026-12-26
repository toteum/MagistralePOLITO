package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * MR2 - Job 1, Reducer: conta per citta' e tiene il MASSIMO LOCALE.
 *
 * Ogni istanza del reducer riceve solo una parte delle citta': in reduce() aggiorna
 * il "migliore visto finora" (attributi della classe) e lo emette UNA volta in cleanup().
 * Cosi' il job 2 riceve al massimo una riga per ogni reducer del job 1.
 *
 * Numero di reducer del job 1: QUALSIASI >= 1.
 */
class ReducerBigData1 extends Reducer<
                Text,           // Input key type   (citta')
                IntWritable,    // Input value type (1)
                Text,           // Output key type  (citta' migliore locale)
                IntWritable> {  // Output value type (suo conteggio)

    private String bestCity;
    private int bestCount;

    @Override
    protected void setup(Context context) {
        bestCity = null;
        bestCount = -1;
    }

    @Override
    protected void reduce(
            Text key,
            Iterable<IntWritable> values,
            Context context) throws IOException, InterruptedException {

        int count = 0;
        for (IntWritable v : values)
            count += v.get();

        String city = key.toString();

        // TIE-BREAK: a parita' vince la citta' alfabeticamente PRIMA (compareTo < 0).
        //  - "the last ... in alphabetical order"  -> city.compareTo(bestCity) > 0
        //  - "the first year" (chiave numerica)    -> year < bestYear
        if (count > bestCount || (count == bestCount && city.compareTo(bestCity) < 0)) {
            bestCount = count;
            bestCity = city;
        }
    }

    @Override
    protected void cleanup(Context context) throws IOException, InterruptedException {
        if (bestCity != null)                       // il reducer potrebbe non aver ricevuto chiavi
            context.write(new Text(bestCity), new IntWritable(bestCount));
    }
}
