/*----------------------------------------------------------------------------
 * Lab 10 - Exercise 2
 *----------------------------------------------------------------------------*/
#include "LPC17xx.h"
#include "functions.h"

volatile uint8_t NUMBER = 0;            /* number of collisions T1 -> T2 */

/*----------------------------------------------------------------------------
 * Called by TIMER2_IRQHandler (TIMER2 request just arrived).
 * Both timers reset their TC on match, so TC = time elapsed since the last
 * request of that timer:
 *   tc1 >= tc2               -> TIMER1 requested before (or with) TIMER2
 *   tc1 - tc2 < WINDOW       -> ... and less than 1 ms before
 *----------------------------------------------------------------------------*/
void check_collision(void)
{
	uint32_t tc2 = LPC_TIM2->TC;
	uint32_t tc1 = LPC_TIM1->TC;

	if (tc1 >= tc2 && (tc1 - tc2) < COLLISION_WINDOW) {
		NUMBER++;
		if (NUMBER == 255)               /* 255 reached -> back to 0 */
			NUMBER = 0;
		LED_Out(NUMBER);
	}
}

/*----------------------------------------------------------------------------
 * KEY1: NUMBER - 1.
 * Runs at lower priority than the timers, so it can be preempted by
 * TIMER2_IRQHandler in the middle of the read-modify-write of NUMBER
 * (LDRB / SUBS / STRB): the increment would be lost. -> critical section.
 * Below 0 the 8-bit value would become 255: by the specification 255 is
 * brought back to 0, so NUMBER stays at 0.
 *----------------------------------------------------------------------------*/
void handle_KEY1(void)
{
	__disable_irq();
	NUMBER--;
	if (NUMBER == 255)
		NUMBER = 0;
	LED_Out(NUMBER);
	__enable_irq();
}
