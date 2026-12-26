/*********************************************************************************************************
**--------------File Info---------------------------------------------------------------------------------
** File name:           IRQ_timer.c
** Descriptions:        Lab 10 - Exercise 1: TIMER2 / TIMER3 drive the software PWM
**                      MR0 -> LED OFF, MR1 -> LED ON (and TC reset)
**                      All the pending flags are served in the same call, MR0 BEFORE MR1:
**                      if both match together the LED ends up ON.
** Correlated files:    timer.h
**--------------------------------------------------------------------------------------------------------
*********************************************************************************************************/
#include "LPC17xx.h"
#include "timer.h"
#include "../functions.h"

void TIMER0_IRQHandler (void)
{
	LPC_TIM0->IR = LPC_TIM0->IR;      /* not used: clear all the flags */
}

void TIMER1_IRQHandler (void)
{
	LPC_TIM1->IR = LPC_TIM1->IR;      /* not used: clear all the flags */
}

void TIMER2_IRQHandler (void)
{
	uint32_t ir = LPC_TIM2->IR;

	if (ir & 1) PWM_match0(TIMER2);  /* MR0: end of T_on  -> LED OFF */
	if (ir & 2) PWM_match1(TIMER2);  /* MR1: end of T     -> LED ON  */

	LPC_TIM2->IR = ir;               /* clear (write 1) only the served flags */
}

void TIMER3_IRQHandler (void)
{
	uint32_t ir = LPC_TIM3->IR;

	if (ir & 1) PWM_match0(TIMER3);
	if (ir & 2) PWM_match1(TIMER3);

	LPC_TIM3->IR = ir;
}

/******************************************************************************
**                            End Of File
******************************************************************************/
