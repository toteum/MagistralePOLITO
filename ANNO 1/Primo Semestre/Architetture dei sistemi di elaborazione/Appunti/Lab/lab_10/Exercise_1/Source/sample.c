/*----------------------------------------------------------------------------
 * Lab 10 - Exercise 1: LED dimming with software PWM (GPIO + timers)
 *
 *  - D11: TIMER2, period 5 ms   (200 Hz) -> above the flicker fusion
 *         threshold: the eye integrates and sees a dimmer, steady LED
 *  - D9 : TIMER3, period 200 ms (5 Hz)   -> below the threshold:
 *         the LED is seen blinking (flicker), not dimmed
 *  - D10: always ON, 100% reference for the visual comparison
 *
 *  At reset both PWMs have duty cycle 50%.
 *  KEY1: brightness 25% -> 50% -> 75% -> 100% -> 25% ... (both LEDs)
 *
 *  MR0 = T_on (LED OFF on match), MR1 = T (LED ON + TC reset on match)
 *  Values in the tables of lab_10.pdf.
 *----------------------------------------------------------------------------*/
#include "LPC17xx.h"
#include "sample.h"
#include "functions.h"

#ifdef SIMULATOR
extern uint8_t ScaleFlag;   /* <- ScaleFlag needs to visible in order for the emulator to find the symbol (can be placed also inside system_LPC17xx.h but since it is RO, it needs more work) */
#endif

int main(void)
{
	SystemInit();                     /* System Initialization (i.e., PLL)  */
	LED_init();                       /* all LEDs off                       */
	BUTTON_init();                    /* INT0, KEY1, KEY2 (EINT0..2)        */
	init_RIT(0x004C4B40);             /* RIT 50 ms (CCLK 100 MHz): debounce */

	PWM_init(TIMER2, LED_PWM_FAST, T2_PERIOD, DEFAULT_DUTY);   /* 200 Hz */
	PWM_init(TIMER3, LED_PWM_SLOW, T3_PERIOD, DEFAULT_DUTY);   /*   5 Hz */
	LED_On(LED_REF);                  /* reference LED, always ON           */

	enable_timer(TIMER2);
	enable_timer(TIMER3);

	LPC_SC->PCON |= 0x1;              /* power-down mode                    */
	LPC_SC->PCON &= ~(0x2);

	while (1) {
		__ASM("wfi");                 /* everything happens in the ISRs     */
	}
}
