package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Exam  - Mapper 1
 */

/* Set the proper data types for the (key,value) pairs */
class MapperBigData1 extends Mapper<
                    LongWritable, // Input key type
                    Text,         // Input value type
                    Text,         // Output key type
                    IntWritable> {// Output value type

    protected void map(
            LongWritable key,   // Input key type
            Text value,         // Input value type
            Context context) throws IOException, InterruptedException {

            /* Implement the map method */
            String line = value.toString();
            String[] fields = line.split(",");
            String MID = fields[0];
            String Accepted = fields[2];
            // Abbiamo spezzato l'input della riga in campi separati da virgola e abbiamo preso il MID e Accepted. 

            if(Accepted.equals("Yes")){
                context.write(new Text(MID), new IntWritable(1));
            }
            // Se Accepted è uguale a "Yes", scriviamo il MID come chiave e 1 come valore nel contesto.
    }    
}
