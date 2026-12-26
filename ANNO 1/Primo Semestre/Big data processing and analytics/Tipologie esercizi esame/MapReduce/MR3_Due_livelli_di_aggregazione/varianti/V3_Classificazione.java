package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;

/*
 * VARIANTE V3 - CLASSIFICARE il risultato del livello 1 e contare le classi  (appello 2023-09-21)
 *
 * Traccia: per ogni serie TV, numero di stagioni lunghe (> 10 episodi) e corte (1..10).
 * Episodes.txt: SID,SeasonNumber,EpisodeNumber,Title,OriginalAirDate
 *
 * Job 1: chiave "SID,SeasonNumber" -> numero di episodi; reducer emette (SID, numEpisodi)
 *        (mapper e reducer come MapperBigData1/ReducerBigData1, senza filtro/soglia)
 * Job 2: il mapper CLASSIFICA ("L" o "S"), il reducer conta le due etichette per serie.
 */
class MR3V3Mapper2 extends Mapper<Text, Text, Text, Text> {

    protected void map(Text key, Text value, Context context)
            throws IOException, InterruptedException {
        int numEpisodes = Integer.parseInt(value.toString());
        context.write(key, new Text(numEpisodes > 10 ? "L" : "S"));
    }
}

class MR3V3Reducer2 extends Reducer<Text, Text, Text, Text> {

    protected void reduce(Text key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {
        int numLong = 0, numShort = 0;
        for (Text v : values) {
            if (v.toString().equals("L")) numLong++;
            else numShort++;
        }
        context.write(key, new Text(numLong + "," + numShort));
    }
}
