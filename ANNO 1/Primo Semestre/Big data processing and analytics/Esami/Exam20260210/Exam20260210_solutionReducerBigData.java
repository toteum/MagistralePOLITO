public class ReducerBigData extends Reducer<
                                            Text,
                                            Text,
                                            Text,
                                            NullWritable> {
    @Override
    protected void reduce(
        Text key,
        Iterable<Text> values,
        Context context)
        throws IOException, InterruptedException {

        int count = 0;
        for (Text v : values) {
            count++;
            if (count >= 500){
                break;
            }
        }
        if (count >= 500) {
            String codU = key.toString().split(",")[0];
            context.write(new Text(codU), new IntWritable(1));
        }
    }
}
