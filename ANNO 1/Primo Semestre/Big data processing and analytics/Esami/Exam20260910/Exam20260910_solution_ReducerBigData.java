package it.polito.bigdata.hadoop;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Exam 10/09/2026 - Exercise 1 - Reducer.
 * Number of distinct airlines serving each busy destination airport in 2025.
 */
class ReducerBigData extends Reducer<
        Text,         // Input key type: destination airport
        Text,         // Input value type: airline
        NullWritable, // Output key type
        Text> {       // Output value type

    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {

        long numberOfFlights2025 = 0;
        Set<String> distinctAirlines = new HashSet<String>();

        /* The complete list of flights for an airport is streamed and is never
         * stored. Only the set of airlines is stored (at most 500 values).
         */
        for (Text airline : values) {
            numberOfFlights2025++;
            distinctAirlines.add(airline.toString());
        }

        if (numberOfFlights2025 >= 5000) {
            String outputLine = key.toString() + "," + distinctAirlines.size();
            context.write(NullWritable.get(), new Text(outputLine));
        }
    }
}
