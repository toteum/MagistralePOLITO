package it.polito.bigdata.hadoop;

import java.io.IOException;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Exam 23/06/2026 - Reducer first job
 * Product without purchases in 2019 and with the maximum number of purchases in 2020.
 */

/* Set the proper data types for the (key,value) pairs */
class ReducerBigData1 extends Reducer<
                    Text,         // Input key type
                    IntWritable,  // Input value type
                    Text,         // Output key type
                    IntWritable> {// Output value type

    String selectedPID;
    int maxNumPurchases2020;

    @Override
    protected void setup(Context context) {
        selectedPID = null;
        maxNumPurchases2020 = -1;
    }

    @Override
    protected void reduce(
            Text key, // Input key type
            Iterable<IntWritable> values, // Input value type
            Context context) throws IOException, InterruptedException {

        int numPurchases2019 = 0;
        int numPurchases2020 = 0;

        /* Count the number of purchases in 2019 and 2020 for this product */
        for (IntWritable value : values) {
            if (value.get() == 2019) {
                numPurchases2019++;
            } else {
                numPurchases2020++;
            }
        }

        /*
         * Consider only the products with no purchases in 2019 and at least one purchase
         * in 2020. Select the local best product for this reducer.
         */
        if (numPurchases2019 == 0 && numPurchases2020 > 0) {
            if (numPurchases2020 > maxNumPurchases2020 ||
                    (numPurchases2020 == maxNumPurchases2020 &&
                     (selectedPID == null || key.toString().compareTo(selectedPID) < 0))) {

                selectedPID = key.toString();
                maxNumPurchases2020 = numPurchases2020;
            }
        }
    }

    @Override
    protected void cleanup(Context context) throws IOException, InterruptedException {
        /* Emit the local best product and its number of purchases in 2020 */
        if (selectedPID != null) {
            context.write(new Text(selectedPID), new IntWritable(maxNumPurchases2020));
        }
    }
}
