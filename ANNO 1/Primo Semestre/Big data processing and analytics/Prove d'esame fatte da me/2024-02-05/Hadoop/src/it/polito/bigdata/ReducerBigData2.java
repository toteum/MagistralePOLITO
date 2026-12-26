package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Exam - Reducer 2
 */

/* Set the proper data types for the (key,value) pairs */
class ReducerBigData2 extends Reducer<
                NullWritable,           // Input key type
                Text,    // Input value type
                Text,           // Output key type
                IntWritable> {  // Output value type

    @Override
    protected void setup(Context context)
            throws IOException, InterruptedException {
        return;
    }

    @Override
    protected void reduce(
        NullWritable key, // Input key type
        Iterable<Text> values, // Input value type
        Context context) throws IOException, InterruptedException {

        /* Implement the reduce method */

        String bestCountry = null;
        int bestCount = -1;

        for (Text v : values) {
            String[] fields = v.toString().split(",");
            String country = fields[0];
            int count = Integer.parseInt(fields[1]);

            if (count > bestCount || (count == bestCount && country.compareTo(bestCountry) < 0)){
            bestCount = count;
            bestCountry = country;
        }
        }
        if (bestCountry != null)
            context.write(new Text(bestCountry), new IntWritable(bestCount));

    }

    @Override
    protected void cleanup(Context context)
            throws IOException, InterruptedException {
        return;
    }
}
