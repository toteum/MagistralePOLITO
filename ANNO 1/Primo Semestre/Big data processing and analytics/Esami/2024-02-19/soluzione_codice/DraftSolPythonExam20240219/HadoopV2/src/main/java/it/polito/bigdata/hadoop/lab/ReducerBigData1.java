package it.polito.bigdata.hadoop.lab;

import java.io.IOException;
import java.util.HashSet;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.mapreduce.Reducer;

/**
 * Reducer first job
 */
class ReducerBigData1 extends Reducer<Text, // Input key type
		Text, // Input value type
		Text, // Output key type
		NullWritable> { // Output value type

	@Override
	protected void reduce(Text key, // Input key type
			Iterable<Text> values, // Input value type
			Context context) throws IOException, InterruptedException {

		// Iterate over the items and check if there are 
		// at least 50 distinct items.
		// To avoid out of memory issues, stop as soon as the value
		// 50 is reached

		HashSet<String> distinctItems = new HashSet<String>();


		String userId = key.toString();
		for (Text itemId: values) {
			// Add the current item in the HashSet. If the item is already
			// in the hashset, the hashset is not updated 
			distinctItems.add(itemId.toString());

			if (distinctItems.size()>=50) {
				// There are at least 50 distict items associated 
				// with this user. I can emit this user and stop iterating.
				context.write(new Text(userId), NullWritable.get()); 

				return;
			}
		}
	}

}
