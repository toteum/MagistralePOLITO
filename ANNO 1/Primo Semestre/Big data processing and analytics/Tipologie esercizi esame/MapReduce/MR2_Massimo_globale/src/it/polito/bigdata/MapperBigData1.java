package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * MR2 - MASSIMO GLOBALE (2 job) - Job 1, Mapper
 *
 * Esempio (appello 2023-02-02): la citta' con il maggior numero di case piccole
 * (SizeSQM < 60); a parita', la prima in ordine alfabetico.
 * Input Houses.txt: HouseID,City,Country,SizeSQM
 *
 * Job 1 = conteggio per chiave (come un word count filtrato) + massimo LOCALE nel reducer
 * Job 2 = un solo reducer che sceglie il massimo GLOBALE fra i massimi locali
 */
class MapperBigData1 extends Mapper<
                    LongWritable, // Input key type
                    Text,         // Input value type
                    Text,         // Output key type   -> citta'
                    IntWritable> {// Output value type -> 1

    protected void map(
            LongWritable key,
            Text value,
            Context context) throws IOException, InterruptedException {

        String[] fields = value.toString().split(",");
        String city = fields[1];
        double sqm = Double.parseDouble(fields[3]);

        if (sqm < 60)                       // filtro della traccia ("less than 60")
            context.write(new Text(city), new IntWritable(1));
    }
}
