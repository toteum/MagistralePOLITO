package it.polito.bigdata.hadoop;

import java.io.IOException;

import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Exam 23/06/2026 - Reducer second job
 * Product without purchases in 2019 and with the maximum number of purchases in 2020.
 */

/* Set the proper data types for the (key,value) pairs */
class ReducerBigData2 extends Reducer<
                    NullWritable,         // Input key type
                    ProductCountWritable, // Input value type
                    Text,                 // Output key type
                    NullWritable> {// Output value type

    @Override
    protected void reduce(
            NullWritable key, // Input key type
            Iterable<ProductCountWritable> values, // Input value type
            Context context) throws IOException, InterruptedException {

        ProductCountWritable selectedProduct = null;

        /* Select the global best product among the local best products */
        for (ProductCountWritable currentProduct : values) {
            if (selectedProduct == null || currentProduct.compareTo(selectedProduct) > 0) {
                selectedProduct = new ProductCountWritable(currentProduct);
            }
        }

        /* Emit the selected product and its number of purchases in 2020 */
        if (selectedProduct != null) {
            context.write(new Text(selectedProduct.toString()), NullWritable.get());
        }
    }
}
