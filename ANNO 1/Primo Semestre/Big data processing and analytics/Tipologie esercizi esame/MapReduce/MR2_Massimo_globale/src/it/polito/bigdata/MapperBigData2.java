package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * MR2 - Job 2, Mapper: legge l'output del job 1 (KeyValueTextInputFormat:
 * chiave = testo prima del TAB, valore = testo dopo il TAB) e manda tutto
 * alla STESSA chiave (NullWritable) -> un solo gruppo -> un solo reducer vede tutto.
 */
class MapperBigData2 extends Mapper<
                    Text,           // Input key type   (citta')
                    Text,           // Input value type (conteggio, come testo)
                    NullWritable,   // Output key type  (chiave unica)
                    Text> {         // Output value type ("citta',conteggio")

    protected void map(
            Text key,
            Text value,
            Context context) throws IOException, InterruptedException {

        context.write(NullWritable.get(), new Text(key.toString() + "," + value.toString()));
    }
}
