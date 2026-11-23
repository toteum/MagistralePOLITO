package it.polito.bigdata.hadoop;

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
 * MapReduce program
 */
public class DriverBigData extends Configured
    implements Tool {

  @Override
  public int run(String[] args) throws Exception {

    Path inputPath;
    Path outputDirJob1;
    Path outputDirJob2;
    int numberOfReducersJob1;
    int numberOfReducersJob2;
    int exitCode;

    // Parse the parameters
    if (args.length != 4) {
      System.err.println("Usage: DriverBigData <num reducers job 1> <input path> <output path job 1> <output path job 2>");
      return -1;
    }

    // Number of instances of the reducer class of the first job
    // Any value >=1
    numberOfReducersJob1 = Integer.parseInt(args[0]);

    // Folder containing the input data
    inputPath = new Path(args[1]);

    // Output folder of the first job
    outputDirJob1 = new Path(args[2]);

    // Output folder of the second job
    outputDirJob2 = new Path(args[3]);

    // One single instance of the reducer class for the second job
    numberOfReducersJob2 = 1;

    Configuration conf = this.getConf();

    // Define a new job
    Job job = Job.getInstance(conf);

    // Assign a name to the job
    job.setJobName("DBD Exam 23/06/2026 - step 1");

    // Set path of the input file/folder (if it is a folder, the job reads all the
    // files in the specified folder) for this job
    FileInputFormat.addInputPath(job, inputPath);

    // Set path of the output folder for this job
    FileOutputFormat.setOutputPath(job, outputDirJob1);

    // Specify the class of the Driver for this job
    job.setJarByClass(DriverBigData.class);

    // Set job input format
    job.setInputFormatClass(TextInputFormat.class);

    // Set job output format
    job.setOutputFormatClass(TextOutputFormat.class);

    // Set map class
    job.setMapperClass(MapperBigData1.class);

    // Set map output key and value classes
    job.setMapOutputKeyClass(Text.class);
    job.setMapOutputValueClass(IntWritable.class);

    // Set reduce class
    job.setReducerClass(ReducerBigData1.class);

    // Set reduce output key and value classes
    job.setOutputKeyClass(Text.class);
    job.setOutputValueClass(IntWritable.class);

    // Set number of reducers
    job.setNumReduceTasks(numberOfReducersJob1);

    // Execute the job and wait for completion
    if (job.waitForCompletion(true) == true) {
      // Define the second job
      Job job2 = Job.getInstance(conf);

      // Assign a name to the job
      job2.setJobName("DBD Exam 23/06/2026 - step 2");

      // Set path of the input file/folder for this second job.
      // The input folder of the second job is equal to the output folder of the first job.
      FileInputFormat.addInputPath(job2, outputDirJob1);

      // Set path of the output folder for this job
      FileOutputFormat.setOutputPath(job2, outputDirJob2);

      // Specify the class of the Driver for this job
      job2.setJarByClass(DriverBigData.class);

      // Set job input format
      job2.setInputFormatClass(KeyValueTextInputFormat.class);

      // Set job output format
      job2.setOutputFormatClass(TextOutputFormat.class);

      // Set map class
      job2.setMapperClass(MapperBigData2.class);

      // Set map output key and value classes
      job2.setMapOutputKeyClass(NullWritable.class);
      job2.setMapOutputValueClass(ProductCountWritable.class);

      // Set reduce class
      job2.setReducerClass(ReducerBigData2.class);

      // Set reduce output key and value classes
      job2.setOutputKeyClass(Text.class);
      job2.setOutputValueClass(NullWritable.class);

      // Set number of reducers
      job2.setNumReduceTasks(numberOfReducersJob2);

      // Execute the job and wait for completion
      if (job2.waitForCompletion(true) == true)
        exitCode = 0;
      else
        exitCode = 1;
    } else
      exitCode = 1;

    return exitCode;
  }

  /**
   * Main of the driver
   */

  public static void main(String args[]) throws Exception {
    // Exploit the ToolRunner class to "configure" and run the Hadoop application
    int res = ToolRunner.run(new Configuration(),
        new DriverBigData(), args);

    System.exit(res);
  }
}
