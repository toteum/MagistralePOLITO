#include "button.h"
#include "LPC17xx.h"

#include "../led/led.h"
#include "../timer/timer.h"
#include "../RIT/RIT.h"
#include "../functions.h"

/* KEY1_DEBOUNCE (functions.h):
 *   1 -> the press is debounced by the RIT (the action runs in RIT_IRQHandler)
 *   0 -> the action runs directly here, at every falling edge of P2.11:
 *        the mechanical bounces of the button generate several edges, so a
 *        single press can execute handle_KEY1() more than once.            */
#ifndef KEY1_DEBOUNCE
#define KEY1_DEBOUNCE 1
#endif

void EINT0_IRQHandler (void)	  	/* INT0 */
{
	enable_RIT();
	NVIC_DisableIRQ(EINT0_IRQn);                  /* disable Button interrupts */
	LPC_PINCON->PINSEL4 &= ~(1 << 20);            /* GPIO pin selection        */
	LPC_SC->EXTINT = (1 << 0);                    /* clear pending interrupt   */
}

void EINT1_IRQHandler (void)	  	/* KEY1 */
{
#if KEY1_DEBOUNCE
	enable_RIT();
	NVIC_DisableIRQ(EINT1_IRQn);
	LPC_PINCON->PINSEL4 &= ~(1 << 22);
#else
	handle_KEY1();                                /* no debouncing */
#endif
	LPC_SC->EXTINT = (1 << 1);
}

void EINT2_IRQHandler (void)	  	/* KEY2 */
{
	enable_RIT();
	NVIC_DisableIRQ(EINT2_IRQn);
	LPC_PINCON->PINSEL4 &= ~(1 << 24);
	LPC_SC->EXTINT = (1 << 2);
}
