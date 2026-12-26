package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * MR4 - INSIEME PICCOLO IN MEMORIA (1 job) - Mapper
 *
 * Esempio (appello 2026-01-27): paesi con piu' di 10000 POI, i cui POI appartengono
 * in tutto ad al massimo 2 categorie. "the total number of distinct categories is 1000
 * (that value can be considered small)" -> le categorie di un paese stanno in un HashSet.
 * Input POIs.txt: POIID,name,category,latitude,longitude,POICountry
 */
class MapperBigData1 extends Mapper<
                    LongWritable, // Input key type
                    Text,         // Input value type
                    Text,         // Output key type   -> paese
                    Text> {       // Output value type -> categoria

    protected void map(
            LongWritable key,
            Text value,
            Context context) throws IOException, InterruptedException {

        String[] fields = value.toString().split(",");
        String category = fields[2];
        String country = fields[5];

        context.write(new Text(country), new Text(category));
    }
}
