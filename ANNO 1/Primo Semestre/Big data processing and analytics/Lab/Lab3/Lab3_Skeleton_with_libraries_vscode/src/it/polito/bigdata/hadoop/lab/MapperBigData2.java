package it.polito.bigdata.hadoop.lab;

import java.io.IOException;
import java.util.Vector;


import org.apache.hadoop.io.NullWritable;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Lab  - Mapper
 */

/* Set the proper data types for the (key,value) pairs */
class MapperBigData2 extends Mapper<
                    Text, // Input key type
                    Text,         // Input value type
                    NullWritable,         // Output key type
                    WordCountWritable> {// Output value type

    private TopKVector<WordCountWritable> top100;

    @Override 
    protected void setup(Context context) {
        // Initialize the TopKVector with K=100
        top100 = new TopKVector<WordCountWritable>(100);
    }
    
    protected void map(
            Text key,   // Input key type
            Text value,         // Input value type
            Context context) throws IOException, InterruptedException {

    		/* Implement the map method */
            top100.updateWithNewElement(new WordCountWritable(key.toString(), Integer.parseInt(value.toString())));
    
    }

    protected void cleanup(Context context) 
    throws IOException, InterruptedException {

        // Emit the top 100 elements
        Vector<WordCountWritable> localTop100 = top100.getLocalTopK();
        for (WordCountWritable element : localTop100) {
            context.write(NullWritable.get(), element);
        }
    }
}
