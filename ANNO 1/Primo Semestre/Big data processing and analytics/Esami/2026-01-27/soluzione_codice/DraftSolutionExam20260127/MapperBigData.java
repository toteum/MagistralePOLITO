public class MapperBigData
        extends Mapper<LongWritable, 
                        Text, 
                        Text, 
                        Text> {


    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String[] fields = value.toString().split(",");
        String category = fields[2];
        String country = fields[5];

        context.write(new Text(country), new Text(category));
    }
}
