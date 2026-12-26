/*----------------------------------------------------------------------------
 * Lab 10 - Exercise 2
 *
 *  - TIMER1: periodic, 211 ms        TIMER2: periodic, 307 ms
 *  - NUMBER (uint8_t) counts the collisions between the TIMER1 and TIMER2
 *    requests, in this order of arrival; at 255 it goes back to 0
 *  - the LEDs show NUMBER
 *  - KEY1: NUMBER - 1
 *  - priorities: TIMER1 = TIMER2 = 0 (highest), KEY1 (EINT1 + RIT) = 1
 *
 *  Expected behaviour: the first collision after ~64.8 s
 *  (lcm(211, 307) ms), then one every 64.777 s.
 *----------------------------------------------------------------------------*/
#include "LPC17xx.h"
#include "sample.h"
#include "functions.h"

#ifdef SIMULATOR
extern uint8_t ScaleFlag;   /* <- ScaleFlag needs to visible in order for the emulator to find the symbol (can be placed also inside system_LPC17xx.h but since it is RO, it needs more work) */
#endif

int main(void)
{
	SystemInit();
	LED_init();
	BUTTON_init();
	init_RIT(0x004C4B40);                         /* 50 ms debouncing          */

	/* periodic timers: MR0 -> interrupt + reset */
	init_timer(TIMER1, 0, 0, CONTROL_INTERRUPT | CONTROL_RESET, T1_TICKS - 1);
	init_timer(TIMER2, 0, 0, CONTROL_INTERRUPT | CONTROL_RESET, T2_TICKS - 1);

	/* priorities */
	set_timer_priority(TIMER1, PRIO_TIMER1);
	set_timer_priority(TIMER2, PRIO_TIMER2);
	NVIC_SetPriority(EINT1_IRQn, PRIO_KEY1);
	NVIC_SetPriority(RIT_IRQn,   PRIO_KEY1);

	LED_Out(NUMBER);

	/* TIMER1 is started first: at every common expiry its request arrives
	   a few ticks before the TIMER2 one (order T1 -> T2)                   */
	enable_timer(TIMER1);
	enable_timer(TIMER2);

	LPC_SC->PCON |= 0x1;                          /* power-down mode           */
	LPC_SC->PCON &= ~(0x2);

	while (1) {
		__ASM("wfi");
	}
}
