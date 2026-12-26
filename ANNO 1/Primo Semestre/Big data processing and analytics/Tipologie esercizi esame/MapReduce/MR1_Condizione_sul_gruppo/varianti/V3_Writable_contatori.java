package it.polito.bigdata;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.Writable;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;

/*
 * VARIANTE V3 - piu' contatori nello stesso valore (classe Writable) + COMBINER
 * (appello 2024-06-20)
 *
 * Traccia: job senza offerte accettate e con piu' di 10 offerte rifiutate con
 * salario > 100000; output (JobID, numero di rifiutate ad alto salario).
 * JobOffers.txt: OfferID,JobID,Salary,Status,SSN
 *
 * All'esame la classe personalizzata va "dichiarata": nome, attributi, toString()
 * (get/set si danno per scontati).
 */
class CountersWritable implements Writable {

    int accepted;   // numero di offerte accettate
    int rejected;   // numero di offerte rifiutate ad alto salario

    public CountersWritable() { }   // costruttore vuoto OBBLIGATORIO per Hadoop

    public CountersWritable(int accepted, int rejected) {
        this.accepted = accepted;
        this.rejected = rejected;
    }

    public void write(DataOutput out) throws IOException {
        out.writeInt(accepted);
        out.writeInt(rejected);
    }

    public void readFields(DataInput in) throws IOException {
        accepted = in.readInt();
        rejected = in.readInt();
    }

    public String toString() {
        return accepted + "," + rejected;
    }
}

class MR1V3Mapper extends Mapper<LongWritable, Text, Text, CountersWritable> {

    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String[] fields = value.toString().split(",");
        String jobId = fields[1];
        double salary = Double.parseDouble(fields[2]);
        String status = fields[3];

        if (status.equals("Accepted"))
            context.write(new Text(jobId), new CountersWritable(1, 0));
        else if (status.equals("Rejected") && salary > 100000)
            context.write(new Text(jobId), new CountersWritable(0, 1));
    }
}

/* Combiner: somma i contatori (stessi tipi in ingresso e in uscita = output del mapper) */
class MR1V3Combiner extends Reducer<Text, CountersWritable, Text, CountersWritable> {

    protected void reduce(Text key, Iterable<CountersWritable> values, Context context)
            throws IOException, InterruptedException {
        int acc = 0, rej = 0;
        for (CountersWritable v : values) {
            acc += v.accepted;
            rej += v.rejected;
        }
        context.write(key, new CountersWritable(acc, rej));
    }
}

class MR1V3Reducer extends Reducer<Text, CountersWritable, Text, Text> {

    protected void reduce(Text key, Iterable<CountersWritable> values, Context context)
            throws IOException, InterruptedException {
        int acc = 0, rej = 0;
        for (CountersWritable v : values) {
            acc += v.accepted;
            rej += v.rejected;
        }
        // NB: la soluzione ufficiale del 2024-06-20 qui scrive "rej > 2": e' un errore, la traccia dice > 10
        if (acc == 0 && rej > 10)
            context.write(key, new Text(String.valueOf(rej)));
    }
}
