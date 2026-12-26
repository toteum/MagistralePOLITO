package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * MR3 - Job 2, Mapper: legge "CodU<TAB>1" (KeyValueTextInputFormat) e lo ripropone
 * con il valore numerico. E' quasi un "identity mapper".
 */
class MapperBigData2 extends Mapper<
                    Text,         // Input key type   (CodU)
                    Text,         // Input value type ("1")
                    Text,         // Output key type  (CodU)
                    IntWritable> {// Output value type (1)

    protected void map(
            Text key,
            Text value,
            Context context) throws IOException, InterruptedException {

        context.write(key, new IntWritable(Integer.parseInt(value.toString())));
    }
}
