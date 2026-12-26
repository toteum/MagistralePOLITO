package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;

/*
 * VARIANTE V2 - "TUTTI" / "100%" / "NESSUNO"  (appello 2025-02-04)
 *
 * Traccia: paesi in cui il 100% degli utenti ha il piano 'free';
 * output (paese, numero di utenti).
 * Users.txt: UID,Name,Surname,Country,PricingPlan
 *
 * Attenzione: qui il mapper NON deve filtrare solo i 'free'! Per sapere che
 * TUTTI sono free bisogna vedere anche i non-free (che rendono falso il gruppo).
 * Errore tipico: filtrare nel mapper e poi non accorgersi dei controesempi.
 *
 * Ottimizzazione: il mapper puo' emettere un flag booleano corto invece della stringa.
 */
class MR1V2Mapper extends Mapper<LongWritable, Text, Text, IntWritable> {

    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String[] fields = value.toString().split(",");
        String country = fields[3];
        String plan = fields[4];

        // 1 = l'utente rispetta la proprieta' (free), 0 = controesempio
        context.write(new Text(country), new IntWritable(plan.equals("free") ? 1 : 0));
    }
}

class MR1V2Reducer extends Reducer<Text, IntWritable, Text, IntWritable> {

    protected void reduce(Text key, Iterable<IntWritable> values, Context context)
            throws IOException, InterruptedException {

        int numUsers = 0;
        boolean allFree = true;

        for (IntWritable v : values) {
            numUsers++;
            if (v.get() == 0)
                allFree = false;   // basta UN controesempio (ma continuo a contare gli utenti)
        }

        if (allFree)
            context.write(key, new IntWritable(numUsers));

        // "NESSUNO ha X"  -> stessa struttura, condizione: numeroDiX == 0
        // "almeno il 90%" -> condizione: (double) numX / numUsers >= 0.9
    }
}
