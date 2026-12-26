/*********************************************************************************************************
**--------------File Info---------------------------------------------------------------------------------
** File name:           lib_timer.c
** Descriptions:        atomic functions to be used by higher sw levels
**                      Lab 10: extended to TIMER2 / TIMER3
**                        - TIMER2/3 are OFF after reset (PCONP bits 22/23 = 0):
**                          init_timer() powers them on and selects PCLK = CCLK/4
**                        - set_match_value(), set_match_control(), set_timer_priority()
** Correlated files:    timer.h, IRQ_timer.c
**--------------------------------------------------------------------------------------------------------
*********************************************************************************************************/
#include "LPC17xx.h"
#include "timer.h"

/* timer_num -> registers (NULL if the number is not valid) */
static LPC_TIM_TypeDef *get_timer(uint8_t timer_num)
{
	switch (timer_num) {
		case 0:  return LPC_TIM0;
		case 1:  return LPC_TIM1;
		case 2:  return LPC_TIM2;
		case 3:  return LPC_TIM3;
		default: return 0;
	}
}

static IRQn_Type get_timer_irq(uint8_t timer_num)
{
	switch (timer_num) {
		case 0:  return TIMER0_IRQn;
		case 1:  return TIMER1_IRQn;
		case 2:  return TIMER2_IRQn;
		default: return TIMER3_IRQn;
	}
}

/******************************************************************************
** power_on_timer2 / power_on_timer3
** TIMER0/1 are powered at reset, TIMER2/3 are not: PCONP bit 22 / bit 23.
** Their peripheral clock is selected in PCLKSEL1 (bits 13:12 and 15:14):
** 00 = CCLK/4 = 25 MHz, the same as TIMER0/1.
******************************************************************************/
void power_on_timer2(void)
{
	LPC_SC->PCONP    |=  (1 << 22);     /* power on TIMER2            */
	LPC_SC->PCLKSEL1 &= ~(3 << 12);     /* PCLK_TIMER2 = CCLK/4       */
}

void power_on_timer3(void)
{
	LPC_SC->PCONP    |=  (1 << 23);     /* power on TIMER3            */
	LPC_SC->PCLKSEL1 &= ~(3 << 14);     /* PCLK_TIMER3 = CCLK/4       */
}

/******************************************************************************
** enable_timer / disable_timer / reset_timer / toggle_timer
** TCR bit0 = counter enable, bit1 = counter reset
******************************************************************************/
void enable_timer(uint8_t timer_num)
{
	LPC_TIM_TypeDef *t = get_timer(timer_num);
	if (t) t->TCR = 1;
}

void disable_timer(uint8_t timer_num)
{
	LPC_TIM_TypeDef *t = get_timer(timer_num);
	if (t) t->TCR = 0;
}

void reset_timer(uint8_t timer_num)
{
	LPC_TIM_TypeDef *t = get_timer(timer_num);
	if (t) t->TCR |= 0x02;
}

void toggle_timer(uint8_t timer_num)
{
	LPC_TIM_TypeDef *t = get_timer(timer_num);
	if (t) t->TCR = !(t->TCR & 1);
}

/******************************************************************************
** init_timer
**   timer_num     : 0..3
**   Prescaler     : PR register (0 -> TC increments every PCLK = 40 ns)
**   MatchReg      : 0..3
**   SRImatchReg   : Stop/Reset/Interrupt bits for that match register
**                   (CONTROL_INTERRUPT | CONTROL_RESET | CONTROL_STOP)
**                   S R I
**                   0 0 1 = 1  interrupt only
**                   0 1 1 = 3  interrupt + reset TC  (periodic timer)
**                   1 0 1 = 5  interrupt + stop
**   TimerInterval : value written in MRx
** The IRQ is enabled in the NVIC with priority 0; use set_timer_priority()
** afterwards to change it.
** Returns 0 = OK, 1 = invalid parameters.
******************************************************************************/
uint32_t init_timer(uint8_t timer_num, uint32_t Prescaler, uint8_t MatchReg, uint8_t SRImatchReg, uint32_t TimerInterval)
{
	LPC_TIM_TypeDef *t = get_timer(timer_num);

	if (t == 0 || MatchReg > 3)
		return 1;

	if (timer_num == 2) power_on_timer2();
	if (timer_num == 3) power_on_timer3();

	t->PR = Prescaler;
	set_match_value(timer_num, MatchReg, TimerInterval);
	set_match_control(timer_num, MatchReg, SRImatchReg);

	NVIC_EnableIRQ(get_timer_irq(timer_num));
	NVIC_SetPriority(get_timer_irq(timer_num), 0);
	return 0;
}

/******************************************************************************
** set_match_value: writes MRx (MR0..MR3 are consecutive registers)
** Can be called while the timer is running (e.g. to change a duty cycle).
******************************************************************************/
void set_match_value(uint8_t timer_num, uint8_t MatchReg, uint32_t value)
{
	LPC_TIM_TypeDef *t = get_timer(timer_num);
	if (t == 0 || MatchReg > 3) return;
	(&t->MR0)[MatchReg] = value;
}

/******************************************************************************
** set_match_control: replaces the 3 MCR bits of match register MatchReg
** (the original init_timer only OR-ed them, so they could not be cleared)
******************************************************************************/
void set_match_control(uint8_t timer_num, uint8_t MatchReg, uint8_t SRImatchReg)
{
	LPC_TIM_TypeDef *t = get_timer(timer_num);
	if (t == 0 || MatchReg > 3) return;
	t->MCR = (t->MCR & ~(7u << (3 * MatchReg))) | ((uint32_t)(SRImatchReg & 7) << (3 * MatchReg));
}

/******************************************************************************
** set_timer_priority: NVIC priority (0 = highest, LPC1768 uses 5 bits: 0..31)
******************************************************************************/
void set_timer_priority(uint8_t timer_num, uint32_t priority)
{
	if (timer_num > 3) return;
	NVIC_SetPriority(get_timer_irq(timer_num), priority);
}

/******************************************************************************
** get_timer_value: current TC (0xFFFFFFFF if timer_num is not valid)
******************************************************************************/
unsigned int get_timer_value(uint8_t timer_num)
{
	LPC_TIM_TypeDef *t = get_timer(timer_num);
	return t ? t->TC : 0xFFFFFFFF;
}

float get_timer_value_in_sec(uint8_t timer_num)
{
	LPC_TIM_TypeDef *t = get_timer(timer_num);
	return t ? (float)(t->TC) / TIMER_CLK : -1;
}

/******************************************************************************
** is_timer_enabled: 1 if TCR bit0 = 1
******************************************************************************/
uint32_t is_timer_enabled(uint8_t timer_num)
{
	LPC_TIM_TypeDef *t = get_timer(timer_num);
	return t ? (t->TCR & 1) : 0;
}

/******************************************************************************
**                            End Of File
******************************************************************************/
