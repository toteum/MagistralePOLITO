package it.polito.bigdata;

import java.io.IOException;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

/**
 * MR1 - CONDIZIONE SUL GRUPPO (1 job)
 *
 * Esempio (appello 2025-02-21): citta' francesi con piu' utenti Premium che Standard.
 * Input Users.txt: Username,Name,Surname,City,Country,PricingPlan
 *
 * Schema generale:
 *   map:    FILTRO sulle righe utili -> emit (CHIAVE DEL GRUPPO, ETICHETTA della riga)
 *   reduce: conta le etichette del gruppo -> se la CONDIZIONE e' vera, emit
 */
class MapperBigData1 extends Mapper<
                    LongWritable, // Input key type   (offset della riga)
                    Text,         // Input value type (riga)
                    Text,         // Output key type  -> citta' (il "gruppo")
                    Text> {       // Output value type -> piano ("Premium" / "Standard")

    protected void map(
            LongWritable key,
            Text value,
            Context context) throws IOException, InterruptedException {

        String[] fields = value.toString().split(",");
        String city = fields[3];
        String country = fields[4];
        String plan = fields[5];

        // 1) FILTRO il prima possibile: meno coppie => meno shuffle.
        //    Emetto solo le righe che servono alla condizione (gli altri 3 piani NON servono).
        if (country.equals("France") && (plan.equals("Premium") || plan.equals("Standard"))) {
            // 2) chiave = gruppo su cui va verificata la condizione
            //    valore = l'informazione minima per verificarla
            context.write(new Text(city), new Text(plan));
        }
    }
}
