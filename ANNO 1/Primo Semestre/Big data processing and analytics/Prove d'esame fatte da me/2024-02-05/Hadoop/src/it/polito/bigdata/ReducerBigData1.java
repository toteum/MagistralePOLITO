package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Exam - Reducer 1
 */

/* Set the proper data types for the (key,value) pairs */
class ReducerBigData1 extends Reducer<
                Text,           // Input key type
                IntWritable,    // Input value type
                Text,           // Output key type
                IntWritable> {  // Output value type

    private String bestCountry;
    private int bestCount;
    
    @Override
    protected void setup(Context context)
            throws IOException, InterruptedException {
        bestCountry = null;
        bestCount = -1;
    }

    @Override
    protected void reduce(
        Text key, // Input key type
        Iterable<IntWritable> values, // Input value type
        Context context) throws IOException, InterruptedException {

        /* Implement the reduce method */
        int count = 0;

        for (IntWritable v : values)
            count += v.get();

        String country = key.toString();

        if (count > bestCount || (count == bestCount && country.compareTo(bestCountry) < 0)){
            bestCount = count;
            bestCountry = country;
        }

    }

    @Override
    protected void cleanup(Context context)
            throws IOException, InterruptedException {

                if (bestCountry != null){
                    context.write(new Text(bestCountry), new IntWritable(bestCount));
                }
    }
}
