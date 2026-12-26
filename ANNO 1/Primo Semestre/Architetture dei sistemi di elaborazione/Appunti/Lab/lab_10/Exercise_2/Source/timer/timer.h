/*********************************************************************************************************
**--------------File Info---------------------------------------------------------------------------------
** File name:           timer.h
** Descriptions:        Prototypes of functions included in the lib_timer, IRQ_timer .c files
**                      Lab 10: library extended to TIMER2 and TIMER3 (power, PCLK, NVIC)
**                      and with helpers to change match registers / MCR / priority at run time.
** Correlated files:    lib_timer.c, IRQ_timer.c
**--------------------------------------------------------------------------------------------------------
*********************************************************************************************************/
#ifndef __TIMER_H
#define __TIMER_H

#include <stdint.h>

#define TIMER0 0
#define TIMER1 1
#define TIMER2 2
#define TIMER3 3

/* PCLK of the timers: PCLKSEL0/1 = 0 in system_LPC17xx.c -> PCLK = CCLK/4 = 25 MHz */
#define CURRCLK      (0x05F5E100)       /* 100 MHz                        */
#define TIMER_CLK    (CURRCLK >> 2)     /* 25 MHz -> 1 tick = 40 ns       */
#define TIMER0_FREQ  TIMER_CLK
#define TIMER1_FREQ  TIMER_CLK
#define TIMER2_FREQ  TIMER_CLK
#define TIMER3_FREQ  TIMER_CLK

/* ticks for a given time (prescaler = 0) */
#define MS_TO_TICKS(ms)   ((uint32_t)(ms) * (TIMER_CLK / 1000u))
#define US_TO_TICKS(us)   ((uint32_t)(us) * (TIMER_CLK / 1000000u))

/* MCR bits for one match register (shifted by 3*MatchReg inside the library) */
#define CONTROL_NULL       (0)
#define CONTROL_INTERRUPT  (1 << 0)    /* MRxI */
#define CONTROL_RESET      (1 << 1)    /* MRxR */
#define CONTROL_STOP       (1 << 2)    /* MRxS */

/* lib_timer.c */
uint32_t init_timer( uint8_t timer_num, uint32_t Prescaler, uint8_t MatchReg, uint8_t SRImatchReg, uint32_t TimerInterval );
void     enable_timer( uint8_t timer_num );
void     disable_timer( uint8_t timer_num );
void     reset_timer( uint8_t timer_num );
void     toggle_timer( uint8_t timer_num );
unsigned int get_timer_value( uint8_t timer_num );
float    get_timer_value_in_sec( uint8_t timer_num );
uint32_t is_timer_enabled( uint8_t timer_num );
void     power_on_timer2( void );
void     power_on_timer3( void );

/* new in lab 10 */
void     set_match_value( uint8_t timer_num, uint8_t MatchReg, uint32_t value );
void     set_match_control( uint8_t timer_num, uint8_t MatchReg, uint8_t SRImatchReg );
void     set_timer_priority( uint8_t timer_num, uint32_t priority );

/* IRQ_timer.c */
void TIMER0_IRQHandler (void);
void TIMER1_IRQHandler (void);
void TIMER2_IRQHandler (void);
void TIMER3_IRQHandler (void);

#endif /* end __TIMER_H */
