package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;

/*
 * VARIANTE V1 - "A piu' di B" con il trucco +1 / -1  (appello 2022-02-02)
 *
 * Traccia: aziende con piu' app GRATUITE che a pagamento nella categoria Game;
 * output (azienda, numero di app Game).
 * Apps.txt: AppId,AppName,Price,Category,Company
 *
 * Idea: il mapper emette +1 per A e -1 per B. Nel reducer:
 *   somma > 0   <=>  #A > #B
 *   numero di valori = #A + #B (totale del gruppo)
 *
 * All'esame rinomina le classi in MapperBigData1 / ReducerBigData1.
 */
class MR1V1Mapper extends Mapper<LongWritable, Text, Text, IntWritable> {

    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String[] fields = value.toString().split(",");
        double price = Double.parseDouble(fields[2]);
        String category = fields[3];
        String company = fields[4];

        if (category.equals("Game")) {
            if (price == 0)
                context.write(new Text(company), new IntWritable(+1)); // gratuita
            else
                context.write(new Text(company), new IntWritable(-1)); // a pagamento
        }
    }
}

class MR1V1Reducer extends Reducer<Text, IntWritable, Text, IntWritable> {

    protected void reduce(Text key, Iterable<IntWritable> values, Context context)
            throws IOException, InterruptedException {

        int diff = 0;     // #gratuite - #a pagamento
        int total = 0;    // #app Game dell'azienda

        for (IntWritable v : values) {
            diff += v.get();
            total++;
        }

        if (diff > 0)
            context.write(key, new IntWritable(total));
    }
}

/*
 * NOTA COMBINER: qui NON si puo' usare un combiner che somma i +1/-1, perche'
 * il reducer conta anche il NUMERO di valori (total): dopo la combinazione
 * quel numero sarebbe sbagliato. Se serve il combiner, usare la variante V3
 * (Writable con due contatori, che sono entrambi sommabili).
 */
