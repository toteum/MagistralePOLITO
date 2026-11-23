package it.polito.bigdata.hadoop.lab;

import java.io.IOException;
import java.util.ArrayList;
import java.util.TreeSet;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Lab  - Mapper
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

            String[] fields = value.toString().split(",");

            // Prodotti distinti e ordinati (campo 0 = ID utente, escluso)
            TreeSet<String> products = new TreeSet<String>();
            for (int i = 1; i < fields.length; i++) {
                products.add(fields[i]);
            }

            // Lista per poter accedere per indice
            ArrayList<String> list = new ArrayList<String>(products);

            // Tutte le coppie (i<j): ogni coppia appare in un solo ordine
            for (int i = 0; i < list.size() - 1; i++) {
                for (int j = i + 1; j < list.size(); j++) {
                    context.write(new Text(list.get(i) + "," + list.get(j)),
                                new IntWritable(1));
                }
            }

    }
}
