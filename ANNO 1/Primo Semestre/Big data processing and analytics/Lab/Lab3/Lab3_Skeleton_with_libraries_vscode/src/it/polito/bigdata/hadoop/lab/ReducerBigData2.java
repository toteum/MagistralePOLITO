package it.polito.bigdata.hadoop.lab;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;
import java.util.Vector;

/**
 * Lab - Reducer
 */

/* Set the proper data types for the (key,value) pairs */
class ReducerBigData2 extends Reducer<
                NullWritable,           // Input key type
                WordCountWritable,    // Input value type
                Text,           // Output key type
                IntWritable> {  // Output value type
    
    @Override
    protected void reduce(
        NullWritable key, // Input key type
        Iterable<WordCountWritable> values, // Input value type
        Context context) throws IOException, InterruptedException {

		/* Implement the reduce method */

        // Initialize a TopKVector to keep track of the top 100 elements
        TopKVector<WordCountWritable> globalTop100 = new TopKVector<WordCountWritable>(100);

        // Iterate through the values and update the global top 100
        for (WordCountWritable value : values) {
            globalTop100.updateWithNewElement(new WordCountWritable(value));
        }

        // Emit the top 100 elements
        Vector<WordCountWritable> top100 = globalTop100.getLocalTopK();

        for (WordCountWritable element : top100) {
            context.write(new Text(element.getWord()), new IntWritable(element.getCount()));
        }
        
    	
    }
}
