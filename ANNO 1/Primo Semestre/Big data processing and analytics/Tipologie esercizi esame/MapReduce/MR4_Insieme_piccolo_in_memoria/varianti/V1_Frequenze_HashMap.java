package it.polito.bigdata;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;

/*
 * VARIANTE V1 - VALORE PIU' FREQUENTE PER GRUPPO con HashMap  (appello 2025-06-12)
 *
 * Traccia: per ogni coppia (citta', anno di costruzione) la classe energetica piu' frequente;
 * a parita' la prima in ordine alfabetico. "the number of distinct values assumed by
 * EnergyEfficiencyClass is seven" -> la mappa classe->conteggio sta in memoria.
 * Buildings.csv: BuildingID,City,Country,SquareMeters,BuildingType,YearOfConstruction,EnergyEfficiencyClass
 * Output: City,YearOfConstruction,MostFrequentEnergyClass
 */
class MR4V1Mapper extends Mapper<LongWritable, Text, Text, Text> {

    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {
        String[] fields = value.toString().split(",");
        context.write(new Text(fields[1] + "," + fields[5]), new Text(fields[6]));
    }
}

class MR4V1Reducer extends Reducer<Text, Text, Text, NullWritable> {

    protected void reduce(Text key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {
        HashMap<String, Integer> freq = new HashMap<String, Integer>();
        for (Text v : values) {
            String c = v.toString();
            freq.put(c, freq.getOrDefault(c, 0) + 1);
        }

        String best = null;
        int bestCount = -1;
        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            if (e.getValue() > bestCount || (e.getValue() == bestCount && e.getKey().compareTo(best) < 0)) {
                bestCount = e.getValue();
                best = e.getKey();
            }
        }
        // output "City,Year,Classe": tutto nella chiave, valore NullWritable (niente TAB finale)
        context.write(new Text(key.toString() + "," + best), NullWritable.get());
    }
}
