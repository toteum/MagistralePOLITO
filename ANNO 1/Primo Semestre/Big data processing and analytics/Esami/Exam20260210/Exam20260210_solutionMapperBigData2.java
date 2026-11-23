public class MapperBigData
        extends Mapper<LongWritable, 
                        Text, 
                        Text, 
                        Text> {


    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String[] fields = value.toString().split("\t");
        context.write(new Text(fields[0]), new IntWritable(1));
    }
}
