/*********************************************************************************************************
**--------------File Info---------------------------------------------------------------------------------
** File name:           IRQ_RIT.c
** Descriptions:        RIT handler: software debouncing of INT0, KEY1, KEY2 (polling every 50 ms)
**                      Lab 10: KEY1 -> handle_KEY1() (see functions.c)
** Correlated files:    RIT.h
**--------------------------------------------------------------------------------------------------------
*********************************************************************************************************/
#include "LPC17xx.h"
#include "RIT.h"
#include "../led/led.h"
#include "../sample.h"
#include "../functions.h"

/* debouncing counters: number of RIT periods the button has been seen pressed */
volatile int down_0 = 0;
volatile int down_1 = 0;
volatile int down_2 = 0;

/******************************************************************************
** Function name:		RIT_IRQHandler
**
** Descriptions:		When a button interrupt fires, the EINT handler disables it,
**                      turns the pin into GPIO and enables the RIT. Here the pin is
**                      sampled every 50 ms: the action is executed once, at the first
**                      sample that sees the button still pressed (bounces are over);
**                      when the button is released the EINT is enabled again.
******************************************************************************/
void RIT_IRQHandler(void)
{
	/* INT0 */
	if ((LPC_PINCON->PINSEL4 & (1 << 20)) == 0) {
		down_0++;
		if ((LPC_GPIO2->FIOPIN & (1 << 10)) == 0) {      /* still pressed  */
			if (down_0 == 1) {
				/* INT0 short press: not used */
			}
		} else {                                           /* released       */
			down_0 = 0;
			NVIC_EnableIRQ(EINT0_IRQn);
			LPC_PINCON->PINSEL4 |= (1 << 20);              /* back to EINT0  */
		}
	}

	/* KEY1 */
	if ((LPC_PINCON->PINSEL4 & (1 << 22)) == 0) {
		down_1++;
		if ((LPC_GPIO2->FIOPIN & (1 << 11)) == 0) {      /* still pressed  */
			if (down_1 == 1) {
				handle_KEY1();                             /* ONE action per press */
			}
		} else {                                           /* released       */
			down_1 = 0;
			NVIC_EnableIRQ(EINT1_IRQn);
			LPC_PINCON->PINSEL4 |= (1 << 22);              /* back to EINT1  */
		}
	}

	/* KEY2 */
	if ((LPC_PINCON->PINSEL4 & (1 << 24)) == 0) {
		down_2++;
		if ((LPC_GPIO2->FIOPIN & (1 << 12)) == 0) {      /* still pressed  */
			if (down_2 == 1) {
				/* KEY2 short press: not used */
			}
		} else {                                           /* released       */
			down_2 = 0;
			NVIC_EnableIRQ(EINT2_IRQn);
			LPC_PINCON->PINSEL4 |= (1 << 24);              /* back to EINT2  */
		}
	}

	/* stop the RIT only when no button is being debounced */
	if ((LPC_PINCON->PINSEL4 & ((1 << 20) | (1 << 22) | (1 << 24))) == ((1 << 20) | (1 << 22) | (1 << 24))) {
		disable_RIT();
		reset_RIT();
	}

	LPC_RIT->RICTRL |= 0x1;	/* clear interrupt flag */
}

/******************************************************************************
**                            End Of File
******************************************************************************/
