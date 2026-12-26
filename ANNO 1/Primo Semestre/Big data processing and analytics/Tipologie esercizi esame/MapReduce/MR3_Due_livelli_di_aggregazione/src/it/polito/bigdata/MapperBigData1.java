package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * MR3 - DUE LIVELLI DI AGGREGAZIONE (2 job) - Job 1, Mapper
 *
 * Esempio (appello 2026-02-10): utenti con almeno 10 POI distinti in cui hanno fatto
 * almeno 500 check-in nel 2024. Input Checkins_SNA.txt: CodU,Timestamp,POIID
 *
 * Livello 1 (job 1): chiave = COPPIA (utente, POI)  -> conto i check-in della coppia
 * Livello 2 (job 2): chiave = UTENTE                -> conto le coppie "buone"
 */
class MapperBigData1 extends Mapper<
                    LongWritable, // Input key type
                    Text,         // Input value type
                    Text,         // Output key type   -> "CodU,POIID"
                    IntWritable> {// Output value type -> 1

    protected void map(
            LongWritable key,
            Text value,
            Context context) throws IOException, InterruptedException {

        String[] fields = value.toString().split(",");
        String codU = fields[0];
        String timestamp = fields[1];
        String poi = fields[2];

        if (timestamp.startsWith("2024"))      // filtro sull'anno
            context.write(new Text(codU + "," + poi), new IntWritable(1));
    }
}
