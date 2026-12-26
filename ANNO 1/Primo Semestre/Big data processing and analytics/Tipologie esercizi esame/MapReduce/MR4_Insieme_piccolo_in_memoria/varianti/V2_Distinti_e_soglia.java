package it.polito.bigdata;

import java.io.IOException;
import java.util.HashSet;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;

/*
 * VARIANTE V2 - SOGLIA sul totale + NUMERO DI DISTINTI piccolo  (appello 2026-09-10)
 *
 * Traccia: per ogni aeroporto di destinazione con almeno 5000 voli nel 2025, il numero di
 * compagnie DISTINTE. "the flight records for one destination airport cannot be stored ...
 * whereas the distinct airlines can (at most 500)".
 * Flights.txt: FlightID,Airline,DepartureAirport,DestAirport,DepartureTimestamp,...
 * Output: DestAirport,numeroCompagnieDistinte
 *
 * Niente combiner: togliendo i duplicati si perderebbe il numero di voli,
 * sommando i voli si perderebbero le compagnie distinte.
 */
class MR4V2Mapper extends Mapper<LongWritable, Text, Text, Text> {

    protected void map(LongWritable key, Text value, Context context)
            throws IOException, InterruptedException {
        String[] fields = value.toString().split(",");
        if (fields[4].startsWith("2025/"))
            context.write(new Text(fields[3]), new Text(fields[1]));
    }
}

class MR4V2Reducer extends Reducer<Text, Text, Text, NullWritable> {

    protected void reduce(Text key, Iterable<Text> values, Context context)
            throws IOException, InterruptedException {
        long numFlights = 0;                              // i voli si CONTANO, non si salvano
        HashSet<String> airlines = new HashSet<String>(); // le compagnie (poche) si salvano
        for (Text v : values) {
            numFlights++;
            airlines.add(v.toString());
        }
        if (numFlights >= 5000)
            context.write(new Text(key.toString() + "," + airlines.size()), NullWritable.get());
    }
}
