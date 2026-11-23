public class ReducerBigData extends Reducer<
                                            Text,
                                            IntWritable,
                                            Text,
                                            NullWritable> {
    @Override
    protected void reduce(
        Text key,
        Iterable<IntWritable> values,
        Context context)
        throws IOException, InterruptedException {

        int poiCount = 0;
        for (IntWritable v : values) {
            poiCount++;
            if (poiCount >= 10) {
                context.write(key, NullWritable.get());
                return;
            }
        }
    }
}
