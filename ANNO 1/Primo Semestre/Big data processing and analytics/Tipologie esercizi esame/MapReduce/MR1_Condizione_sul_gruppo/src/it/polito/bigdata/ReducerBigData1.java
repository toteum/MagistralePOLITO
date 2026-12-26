package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * MR1 - Reducer: un gruppo (citta') alla volta, con tutte le sue etichette.
 *
 * Il reducer NON memorizza i valori in una lista: li scorre una volta sola
 * e aggiorna dei contatori (memoria O(1) per gruppo -> va bene anche con milioni di valori).
 *
 * Numero di reducer: QUALSIASI >= 1, perche' ogni gruppo e' indipendente dagli altri.
 */
class ReducerBigData1 extends Reducer<
                Text,           // Input key type   (citta')
                Text,           // Input value type (piano)
                Text,           // Output key type  (citta')
                NullWritable> { // Output value type (niente: output = solo la citta')

    @Override
    protected void reduce(
            Text key,
            Iterable<Text> values,
            Context context) throws IOException, InterruptedException {

        int numPremium = 0;
        int numStandard = 0;

        for (Text v : values) {
            if (v.toString().equals("Premium"))
                numPremium++;
            else
                numStandard++;
        }

        // CONDIZIONE sul gruppo (attenzione a > vs >=: rileggere la traccia!)
        if (numPremium > numStandard)
            context.write(key, NullWritable.get());
    }
}
