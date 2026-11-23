package it.polito.bigdata.hadoop;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Exam 23/06/2026 - Mapper first job
 * Product without purchases in 2019 and with the maximum number of purchases in 2020.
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

        /* Purchases.txt: PurchID,CID,PID,PurchTimestamp */
        String[] fields = value.toString().split(",");

        String pid = fields[2];
        String year = fields[3].substring(0, 4);

        /* Emit only the purchases made in 2019 or 2020 */
        if (year.equals("2019")) {
            context.write(new Text(pid), new IntWritable(2019));
        } else if (year.equals("2020")) {
            context.write(new Text(pid), new IntWritable(2020));
        }
    }
}
