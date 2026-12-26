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

    String maxCity;
    int maxCount;

    @Override
    protected void setup(Context context)
            throws IOException, InterruptedException {
        this.maxCity = null;
        this.maxCount = -1;
    }

    @Override
    protected void reduce(
        Text key, // Input key type
        Iterable<IntWritable> values, // Input value type
        Context context) throws IOException, InterruptedException {

        /* Implement the reduce method */

        int sum = 0;
        String city = key.toString();
        for (IntWritable v : values) {
            sum += v.get();
        }

        if (sum > this.maxCount || (sum == this.maxCount && city.compareTo(this.maxCity) < 0)) {
            this.maxCount = sum;
            this.maxCity = city;
        }

    }

    @Override
    protected void cleanup(Context context)
            throws IOException, InterruptedException {
                if (this.maxCity != null) {
                    context.write(new Text(this.maxCity), new IntWritable(this.maxCount));
                }
    }
}
