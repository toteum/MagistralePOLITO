/*********************************************************************************************************
**--------------File Info---------------------------------------------------------------------------------
** File name:           IRQ_timer.c
** Descriptions:        Lab 10 - Exercise 2: TIMER1 (211 ms) and TIMER2 (307 ms)
**                      Same priority: if both requests are pending, the NVIC serves
**                      TIMER1 first (lower IRQ number), then TIMER2 (tail-chaining).
** Correlated files:    timer.h
**--------------------------------------------------------------------------------------------------------
*********************************************************************************************************/
#include "LPC17xx.h"
#include "timer.h"
#include "../functions.h"

void TIMER0_IRQHandler (void)
{
	LPC_TIM0->IR = LPC_TIM0->IR;      /* not used */
}

void TIMER1_IRQHandler (void)
{
	/* TIMER1 request: nothing to do here, the time of the request is
	   kept by TC1 itself (reset on match) and read by TIMER2_IRQHandler */
	LPC_TIM1->IR = 1;                 /* clear MR0 flag */
}

void TIMER2_IRQHandler (void)
{
	check_collision();                /* did TIMER1 request just before? */
	LPC_TIM2->IR = 1;                 /* clear MR0 flag */
}

void TIMER3_IRQHandler (void)
{
	LPC_TIM3->IR = LPC_TIM3->IR;      /* not used */
}

/******************************************************************************
**                            End Of File
******************************************************************************/
