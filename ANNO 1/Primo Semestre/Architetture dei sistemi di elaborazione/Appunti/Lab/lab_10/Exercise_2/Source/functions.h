#ifndef FUNCTIONS_H
#define FUNCTIONS_H

#include <stdint.h>
#include "timer/timer.h"
#include "led/led.h"

/*----------------------------------------------------------------------------
 * Lab 10 - Exercise 2: collisions between TIMER1 and TIMER2 requests
 *----------------------------------------------------------------------------*/

/* Periods. With MCR "interrupt + reset" the TC counts 0..MR0, i.e. MR0+1 ticks,
   so MR0 = ticks - 1 gives EXACTLY 211.000 ms and 307.000 ms.            */
#define T1_TICKS        MS_TO_TICKS(211)   /* 5275000 -> MR0 = 0x00507D77 */
#define T2_TICKS        MS_TO_TICKS(307)   /* 7675000 -> MR0 = 0x00751C77 */

/* Two requests "collide" when the TIMER2 request arrives less than 1 ms
   after the TIMER1 request (TIMER1 first). 1 ms is the resolution of the
   two periods: since 211 and 307 are coprime, this happens only when the two
   timers expire together, i.e. every lcm(211, 307) = 64777 ms (~64.8 s).   */
#define COLLISION_WINDOW  MS_TO_TICKS(1)

/* Interrupt priorities (0 = highest). Timers: highest, KEY1 below.        */
#define PRIO_TIMER1     0
#define PRIO_TIMER2     0
#define PRIO_KEY1       1      /* EINT1 and RIT (where KEY1 is served)      */

/* 1 = KEY1 debounced with the RIT (solution), 0 = plain EINT1 (shows the issue) */
#define KEY1_DEBOUNCE   1

extern volatile uint8_t NUMBER;

void check_collision(void);    /* called by TIMER2_IRQHandler            */
void handle_KEY1(void);        /* NUMBER - 1                             */

#endif
