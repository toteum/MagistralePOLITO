#ifndef UTILS_H
#define UTILS_H

/* Ritardi con ciclo for vuoto (valori approssimati: CPU a 100 MHz,
   circa 8 cicli di clock per iterazione -> ~12.5 M iterazioni/s).
   Se sulla scheda/simulatore i tempi non tornano, ritoccare questi valori. */
#define DELAY_STEP   6000000u     /* ~0.5 s tra due passi dell'LFSR  */
#define DELAY_MASK  25000000u     /* ~2 s per mostrare la maschera  */
#define DELAY_2S    25000000u     /* ~2 s per mostrare la lunghezza */

void delay(unsigned int n);

/* funzione in assembly (Source/ASM/ASM_functs.s) */
extern unsigned char lfsr_step(unsigned char current_state,
                               unsigned char taps,
                               int *output_bit);

#endif
