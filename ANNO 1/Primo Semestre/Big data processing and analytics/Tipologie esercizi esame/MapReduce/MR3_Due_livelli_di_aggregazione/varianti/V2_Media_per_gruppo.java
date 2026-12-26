package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;

/*
 * VARIANTE V2 - MEDIA di un conteggio  (appello 2023-02-15)
 *
 * Traccia: paesi con un numero medio di case per citta' > 10000; output "paese, media".
 * Houses.txt: HID,City,Country,YearBuilt
 *
 * Job 1: chiave = "city,country" (la citta' da sola non basta: stesso nome in paesi diversi!)
 *        reducer: emette (country, numero di case della citta')
 * Job 2: mapper identity (Text,Text -> Text,IntWritable); reducer: somma/numero valori = media
 *
 * Il reducer 2 NON ammette un combiner che somma (la media delle medie e' sbagliata).
 */
class MR3V2Mapper1 extends Mapper<LongWritable, Text, Text, IntWritable> {

    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {
        String[] fields = value.toString().split(",");
        context.write(new Text(fields[1] + "," + fields[2]), new IntWritable(1));
    }
}

class MR3V2Reducer1 extends Reducer<Text, IntWritable, Text, IntWritable> {

    protected void reduce(Text key, Iterable<IntWritable> values, Context context)
            throws IOException, InterruptedException {
        int houses = 0;
        for (IntWritable v : values)
            houses += v.get();
        String country = key.toString().split(",")[1];
        context.write(new Text(country), new IntWritable(houses));
    }
}

class MR3V2Reducer2 extends Reducer<Text, IntWritable, Text, DoubleWritable> {

    protected void reduce(Text key, Iterable<IntWritable> values, Context context)
            throws IOException, InterruptedException {
        int sum = 0, numCities = 0;
        for (IntWritable v : values) {
            sum += v.get();
            numCities++;
        }
        double avg = (double) sum / numCities;     // cast PRIMA della divisione
        if (avg > 10000)
            context.write(key, new DoubleWritable(avg));
    }
}
