public class MapperBigData
        extends Mapper<LongWritable, 
                        Text, 
                        Text, 
                        Text> {


    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        String[] fields = value.toString().split(",");
        String codU = fields[0];
        String timestamp = fields[1];
        String poiID = fields[2];

        if (timestamp.startsWith("2024")) {
            context.write(new Text(codU + "," + poiID), new Text("1"));
        }
    }
}
