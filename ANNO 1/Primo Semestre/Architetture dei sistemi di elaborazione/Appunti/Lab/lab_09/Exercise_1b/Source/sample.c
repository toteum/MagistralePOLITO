/*----------------------------------------------------------------------------
 * Lab 09 - Exercise 1.b : lunghezza della sequenza per diverse maschere di tap
 * Per ogni maschera:
 *   1. mostra la maschera sui LED (~2 s)
 *   2. stato = SEED
 *   3. chiama lfsr_step finche' lo stato torna al seed, diventa 0,
 *      oppure si raggiungono 255 passi
 *   4. salva lunghezza ed esito in results[] (Watch / Memory window)
 *   5. mostra la lunghezza sui LED per ~2 s (0 se il seed non e' tornato)
 * Dopo l'ultima maschera ricomincia dalla prima.
 *----------------------------------------------------------------------------*/
#include "LPC17xx.h"
#include "led/led.h"
#include "utils.h"

#ifdef SIMULATOR
extern uint8_t ScaleFlag;
#endif

#define SEED       0x0F   /* seme fisso != 0 (scelto perche' con 0x80 arriva a 0) */
#define MAX_STEPS  255    /* 2^8 - 1: oltre non serve andare                       */

typedef enum {
	OUTCOME_SEED  = 0,    /* tornato al seed               */
	OUTCOME_ZERO  = 1,    /* arrivato allo stato 00000000  */
	OUTCOME_NEVER = 2     /* dopo 255 passi il seed non e' tornato */
} outcome_t;

typedef struct {
	unsigned char taps;
	unsigned int  length;   /* passi eseguiti */
	outcome_t     outcome;
} lfsr_result_t;

const unsigned char tap_masks[] = {
	0x1D,   /* 4,3,2,0  -> massimale (255)          */
	0x71,   /* 6,5,4,0  -> massimale (255)          */
	0x2D,   /* 5,3,2,0  -> massimale (255)          */
	0x0F,   /* 3,2,1,0  -> non massimale            */
	0x11,   /* 4,0      -> non massimale            */
	0x03,   /* 1,0      -> non massimale            */
	0xB8,   /* 7,5,4,3  -> non torna mai al seed    */
	0x80    /* 7        -> arriva a 0               */
};
#define N_MASKS (sizeof(tap_masks) / sizeof(tap_masks[0]))

volatile lfsr_result_t results[N_MASKS];
int output_bit;

static void test_mask(unsigned int k) {
	unsigned char taps  = tap_masks[k];
	unsigned char state = SEED;
	unsigned int  steps = 0;
	outcome_t outcome   = OUTCOME_NEVER;

	do {
		state = lfsr_step(state, taps, &output_bit);
		steps++;
		if (state == SEED) { outcome = OUTCOME_SEED; break; }
		if (state == 0)    { outcome = OUTCOME_ZERO; break; }
	} while (steps < MAX_STEPS);

	results[k].taps    = taps;
	results[k].length  = steps;
	results[k].outcome = outcome;
}

int main(void) {
	unsigned int k;

	SystemInit();
	LED_init();

	while (1) {
		for (k = 0; k < N_MASKS; k++) {
			LED_Out(tap_masks[k]);            /* 1. mostro la maschera */
			delay(DELAY_MASK);

			test_mask(k);                     /* 2-4. */

			/* 5. lunghezza (0 se il seed non e' tornato) */
			LED_Out(results[k].outcome == OUTCOME_SEED ? results[k].length : 0);
			delay(DELAY_2S);
		}
	}
}
