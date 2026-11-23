package it.polito.bigdata.hadoop.lab;

import java.io.IOException;
import java.util.ArrayList;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Lab - Reducer
 */

/* Set the proper data types for the (key,value) pairs */
class ReducerBigData1 extends Reducer<
                Text,           // Input key type
                Text,           // Input value type
                Text,           // Output key type
                DoubleWritable> {  // Output value type
    
    @Override
    protected void reduce(
        Text key, // Input key type
        Iterable<Text> values, // Input value type
        Context context) throws IOException, InterruptedException {

		/* Implement the reduce method */

        double sum = 0;
        int count = 0;
        ArrayList<String> ratings = new ArrayList<String>();

        for (Text value : values) {
            String[] pair = value.toString().split(",");   // pair[0]=ProductId, pair[1]=Score
            sum = sum + Double.parseDouble(pair[1]);
            count++;
            ratings.add(value.toString());
        }

        double average = sum / count;

        // Seconda passata: sulla lista locale (si può rileggere)
        for (String rating : ratings) {
            String[] pair = rating.split(",");   // pair[0]=ProductId, pair[1]=Score
            context.write(new Text(pair[0]), new DoubleWritable(Double.parseDouble(pair[1]) - average));
        }   

        

        
    	
    }
}
