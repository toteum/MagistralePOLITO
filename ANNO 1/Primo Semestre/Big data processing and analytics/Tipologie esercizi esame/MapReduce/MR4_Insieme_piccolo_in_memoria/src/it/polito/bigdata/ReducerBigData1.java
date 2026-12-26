package it.polito.bigdata;

import java.io.IOException;
import java.util.HashSet;

import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * MR4 - Reducer: per ogni paese conta i POI (contatore, NON lista) e raccoglie
 * le categorie DISTINTE in un HashSet (lecito perche' la traccia dice che sono poche).
 * Numero di reducer: QUALSIASI >= 1.
 */
class ReducerBigData1 extends Reducer<
                Text,           // Input key type   (paese)
                Text,           // Input value type (categoria)
                Text,           // Output key type  (paese)
                NullWritable> { // Output value type

    // Valore ridotto per il file di prova: nella traccia e' 10000
    static final int MIN_POIS = 3;
    static final int MAX_CATEGORIES = 2;

    @Override
    protected void reduce(
            Text key,
            Iterable<Text> values,
            Context context) throws IOException, InterruptedException {

        int numPois = 0;
        HashSet<String> categories = new HashSet<String>();   // locale: nuovo per ogni paese

        for (Text v : values) {
            numPois++;
            // Ottimizzazione: oltre MAX_CATEGORIES+1 non serve piu' aggiungere (il paese e' gia' escluso)
            if (categories.size() <= MAX_CATEGORIES)
                categories.add(v.toString());
        }

        if (numPois > MIN_POIS && categories.size() <= MAX_CATEGORIES)
            context.write(key, NullWritable.get());
    }
}
