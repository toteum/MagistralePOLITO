package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Exam - Reducer 1
 */

/* Set the proper data types for the (key,value) pairs */
class ReducerBigData1 extends Reducer<
                Text,           // Input key type
                IntWritable,    // Input value type
                Text,           // Output key type
                IntWritable> {  // Output value type

                    String bestMID;
                    int bestMIDCount;
    @Override
    protected void setup(Context context)
            throws IOException, InterruptedException {
        
                this.bestMID = null;
                this.bestMIDCount = -1;
    }

    @Override
    protected void reduce(
        Text key, // Input key type
        Iterable<IntWritable> values, // Input value type
        Context context) throws IOException, InterruptedException {

        /* Implement the reduce method */

        // semplice ciclo for per contare il numero di volte che un MID è stato accettato
        int count = 0;
        for(IntWritable value : values){
            count += value.get();
        }

        // contronto tra il count corrente e il bestMIDCount per aggiornare il bestMID e bestMIDCount
        // Se il count corrente è uguale al bestMIDCount, confrontiamo le stringhe dei MID per prendere quello con il valore più grande (alfabeticamente)
        if(count > this.bestMIDCount || (count == this.bestMIDCount && key.toString().compareTo(this.bestMID) > 0)){
            this.bestMID = key.toString();
            this.bestMIDCount = count;
        }



    }

    @Override
    protected void cleanup(Context context)
            throws IOException, InterruptedException {
        // Scriviamo il bestMID e il bestMIDCount nel contesto
        if (this.bestMID != null) {
             
        context.write(new Text(this.bestMID), new IntWritable(this.bestMIDCount));
    }
}

}
