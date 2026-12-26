/*----------------------------------------------------------------------------
 * Lab 09 - Exercise 1.a : LFSR a 8 bit
 * - stato iniziale (seed) mostrato sui LED
 * - periodicamente: lfsr_step (assembly) -> nuovo stato -> LED
 *----------------------------------------------------------------------------*/
#include "LPC17xx.h"
#include "led/led.h"
#include "utils.h"

#ifdef SIMULATOR
extern uint8_t ScaleFlag; // serve all'emulatore LandTiger
#endif

#define SEED  0xAA   /* seme scelto liberamente, deve essere != 0 */
#define TAPS  0x1D   /* tap nei bit 4, 3, 2, 0 = 00011101b         */

volatile unsigned char state;   /* stato corrente (da osservare nel Watch) */
int output_bit;                 /* bit uscito all'ultimo passo             */

int main(void) {
	SystemInit();
	LED_init();

	state = SEED;
	LED_Out(state);                       /* mostro il seed */

	while (1) {
		delay(DELAY_STEP);
		state = lfsr_step(state, TAPS, &output_bit);
		LED_Out(state);                     /* LED4 = bit 7 ... LED11 = bit 0 */
	}
}
