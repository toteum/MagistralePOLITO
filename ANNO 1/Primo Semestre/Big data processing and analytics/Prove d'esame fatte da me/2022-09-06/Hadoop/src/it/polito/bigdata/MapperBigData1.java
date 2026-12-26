package it.polito.bigdata;

import java.io.IOException;


import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Exam  - Mapper 1
 */

/* Set the proper data types for the (key,value) pairs */
class MapperBigData1 extends Mapper<
                    LongWritable, // Input key type
                    Text,         // Input value type
                    Text,         // Output key type
                    Text> {        // Output value type

    protected void map(
            LongWritable key,   // Input key type
            Text value,         // Input value type
            Context context) throws IOException, InterruptedException {

            /* Implement the map method */
            String line = value.toString();
            String[] fields = line.split(",");
            String CodDC = fields[0];
            String Date = fields[1];
            String[] dateFields = Date.split("/");
            String Year = dateFields[0];
            String kWh = fields[2];



            if ((Year.equals("2020") || Year.equals("2021")) && Integer.parseInt(kWh) > 1000) {
                context.write(new Text(CodDC), new Text(Year));
            } 
    }
}
