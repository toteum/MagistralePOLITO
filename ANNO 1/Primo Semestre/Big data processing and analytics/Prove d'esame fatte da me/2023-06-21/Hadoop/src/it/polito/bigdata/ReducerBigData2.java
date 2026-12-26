package it.polito.bigdata;

import java.io.IOException;


import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Exam - Reducer 2
 */

/* Set the proper data types for the (key,value) pairs */
class ReducerBigData2 extends Reducer<
                NullWritable,           // Input key type
                Text,    // Input value type
                Text,           // Output key type
                NullWritable> {  // Output value type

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
        NullWritable key, // Input key type
        Iterable<Text> values, // Input value type
        Context context) throws IOException, InterruptedException {

        /* Implement the reduce method */
        for(Text value : values){
            String[] fields = value.toString().split(",");
            String MID = fields[0];
            int count = Integer.parseInt(fields[1]);

            if(count > this.bestMIDCount || (count == this.bestMIDCount && MID.compareTo(this.bestMID) > 0)){
                this.bestMID = MID;
                this.bestMIDCount = count;
            }
        }
        

    }

    @Override
    protected void cleanup(Context context)
            throws IOException, InterruptedException {
        // Scriviamo il bestMID e il bestMIDCount nel contesto
        if (this.bestMID != null) {
            
        context.write(new Text(this.bestMID), NullWritable.get());
    }
}
}
