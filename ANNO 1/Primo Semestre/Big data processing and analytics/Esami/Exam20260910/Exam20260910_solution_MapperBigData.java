package it.polito.bigdata.hadoop;

import java.io.IOException;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * Exam 10/09/2026 - Exercise 1 - Mapper.
 * Number of distinct airlines serving each busy destination airport in 2025.
 */
class MapperBigData extends Mapper<
        LongWritable, // Input key type
        Text,         // Input value type
        Text,         // Output key type: destination airport
        Text> {       // Output value type: airline

    @Override
    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {

        /* Flights.txt:
         * FlightID,Airline,OriginAirport,DestAirport,DepartureTimestamp
         */
        String[] fields = value.toString().split(",", -1);

        String airline = fields[1];
        String destinationAirport = fields[3];
        String departureTimestamp = fields[4];

        // Emit only flights whose scheduled departure belongs to 2025.
        if (departureTimestamp.startsWith("2025/")) {
            context.write(new Text(destinationAirport), new Text(airline));
        }
    }
}
