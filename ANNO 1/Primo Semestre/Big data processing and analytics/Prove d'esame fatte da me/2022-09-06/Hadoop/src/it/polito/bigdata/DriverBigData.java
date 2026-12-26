package it.polito.bigdata;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;

/**
 * DRIVER SOLO PER I TEST IN LOCALE: all'esame NON viene fornito e non va scritto.
 *
 * Argomenti: <inputPath> <outputDir1> <outputDir2>
 * - Se l'esercizio usa un solo job, mettere TWO_JOBS = false.
 * - Aggiornare le classi di output di map/reduce se si cambiano i tipi
 *   nei Mapper/Reducer.
 * - Se MapperBigData2 deve leggere l'output del job 1 come (chiave, valore),
 *   cambiare i suoi tipi di input in <Text, Text> e usare KeyValueTextInputFormat.
 */
public class DriverBigData extends Configured implements Tool {

    static final boolean TWO_JOBS = true;
    static final int NUM_REDUCERS_JOB1 = 1;
    static final int NUM_REDUCERS_JOB2 = 1;

    @Override
    public int run(String[] args) throws Exception {
        Configuration conf = this.getConf();

        Path inputPath = new Path(args[0]);
        Path outputDir1 = new Path(args[1]);

        // ---------------- Job 1 ----------------
        Job job = Job.getInstance(conf);
        job.setJobName("Exam - Job 1");
        job.setJarByClass(DriverBigData.class);

        FileInputFormat.addInputPath(job, inputPath);
        FileOutputFormat.setOutputPath(job, outputDir1);
        job.setInputFormatClass(TextInputFormat.class);
        job.setOutputFormatClass(TextOutputFormat.class);

        job.setMapperClass(MapperBigData1.class);
        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(IntWritable.class);

        // job.setCombinerClass(ReducerBigData1.class);

        job.setReducerClass(ReducerBigData1.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(IntWritable.class);
        job.setNumReduceTasks(NUM_REDUCERS_JOB1);

        if (!job.waitForCompletion(true))
            return 1;
        if (!TWO_JOBS)
            return 0;

        // ---------------- Job 2 ----------------
        Path outputDir2 = new Path(args[2]);
        Job job2 = Job.getInstance(conf);
        job2.setJobName("Exam - Job 2");
        job2.setJarByClass(DriverBigData.class);

        FileInputFormat.addInputPath(job2, outputDir1);
        FileOutputFormat.setOutputPath(job2, outputDir2);
        job2.setInputFormatClass(TextInputFormat.class);
        job2.setOutputFormatClass(TextOutputFormat.class);

        job2.setMapperClass(MapperBigData2.class);
        job2.setMapOutputKeyClass(Text.class);
        job2.setMapOutputValueClass(IntWritable.class);

        job2.setReducerClass(ReducerBigData2.class);
        job2.setOutputKeyClass(Text.class);
        job2.setOutputValueClass(IntWritable.class);
        job2.setNumReduceTasks(NUM_REDUCERS_JOB2);

        return job2.waitForCompletion(true) ? 0 : 1;
    }

    public static void main(String args[]) throws Exception {
        int res = ToolRunner.run(new Configuration(), new DriverBigData(), args);
        System.exit(res);
    }
}
