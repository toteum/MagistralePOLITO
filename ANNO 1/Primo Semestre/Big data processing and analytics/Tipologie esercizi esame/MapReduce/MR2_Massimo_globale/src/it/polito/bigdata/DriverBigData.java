package it.polito.bigdata;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.input.KeyValueTextInputFormat;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;

/**
 * DRIVER SOLO PER I TEST IN LOCALE (all'esame non va scritto).
 * Argomenti: <input> <outputJob1> <outputJob2>
 * Job 1: N reducer (qui 3, per mostrare che il massimo locale funziona). Job 2: 1 reducer.
 */
public class DriverBigData extends Configured implements Tool {

    @Override
    public int run(String[] args) throws Exception {
        Configuration conf = this.getConf();
        Path out1 = new Path(args[1]);

        Job job = Job.getInstance(conf);
        job.setJobName("MR2 - Job 1: conteggio + massimo locale");
        job.setJarByClass(DriverBigData.class);
        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, out1);
        job.setInputFormatClass(TextInputFormat.class);
        job.setOutputFormatClass(TextOutputFormat.class);
        job.setMapperClass(MapperBigData1.class);
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(IntWritable.class);
        job.setReducerClass(ReducerBigData1.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(IntWritable.class);
        job.setNumReduceTasks(3);                       // qualsiasi >= 1
        if (!job.waitForCompletion(true))
            return 1;

        Job job2 = Job.getInstance(conf);
        job2.setJobName("MR2 - Job 2: massimo globale");
        job2.setJarByClass(DriverBigData.class);
        FileInputFormat.addInputPath(job2, out1);
        FileOutputFormat.setOutputPath(job2, new Path(args[2]));
        job2.setInputFormatClass(KeyValueTextInputFormat.class);   // chiave<TAB>valore
        job2.setOutputFormatClass(TextOutputFormat.class);
        job2.setMapperClass(MapperBigData2.class);
        job2.setMapOutputKeyClass(NullWritable.class);
        job2.setMapOutputValueClass(Text.class);
        job2.setReducerClass(ReducerBigData2.class);
        job2.setOutputKeyClass(Text.class);
        job2.setOutputValueClass(IntWritable.class);
        job2.setNumReduceTasks(1);                      // ESATTAMENTE 1
        return job2.waitForCompletion(true) ? 0 : 1;
    }

    public static void main(String[] args) throws Exception {
        System.exit(ToolRunner.run(new Configuration(), new DriverBigData(), args));
    }
}
