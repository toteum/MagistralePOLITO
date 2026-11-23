package it.polito.bigdata.hadoop;

import java.io.IOException;

import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Exam 23/06/2026 - Mapper second job
 * Product without purchases in 2019 and with the maximum number of purchases in 2020.
 */

/* Set the proper data types for the (key,value) pairs */
class MapperBigData2 extends Mapper<
                    Text,                 // Input key type
                    Text,                 // Input value type
                    NullWritable,         // Output key type
                    ProductCountWritable> {// Output value type

    protected void map(
            Text key,   // Input key type
            Text value, // Input value type
            Context context) throws IOException, InterruptedException {

        /* key = PID, value = number of purchases in 2020 */
        ProductCountWritable currentProduct =
                new ProductCountWritable(key.toString(), Integer.parseInt(value.toString()));

        context.write(NullWritable.get(), currentProduct);
    }
}
