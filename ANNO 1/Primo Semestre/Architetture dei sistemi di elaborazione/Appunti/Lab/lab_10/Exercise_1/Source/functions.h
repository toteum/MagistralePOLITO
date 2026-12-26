#ifndef FUNCTIONS_H
#define FUNCTIONS_H

#include <stdint.h>
#include "timer/timer.h"
#include "led/led.h"

/*----------------------------------------------------------------------------
 * Lab 10 - Exercise 1: software PWM (GPIO + timer match registers)
 *
 *   TC = 0 ............ LED ON  (new period)
 *   TC = MR0 .......... LED OFF (MR0: interrupt)
 *   TC = MR1 .......... LED ON  (MR1: interrupt + reset of TC)
 *
 *   T_on = MR0, T_off = MR1 - MR0, T = MR1, duty = MR0 / MR1
 *   (1 tick = 40 ns, PCLK = 25 MHz, prescaler = 0)
 *----------------------------------------------------------------------------*/

/* LEDs (indices of led.h: D11 = 0 ... D4 = 7) */
#define LED_PWM_FAST   D11     /* driven by TIMER2: 200 Hz, no flicker        */
#define LED_REF        D10     /* always ON: 100% reference for the eye       */
#define LED_PWM_SLOW   D9      /* driven by TIMER3: 5 Hz, flicker / blinking  */

/* PWM periods (value of MR1) */
#define T2_PERIOD      MS_TO_TICKS(5)      /* 125000    = 0x0001E848 -> 200 Hz */
#define T3_PERIOD      MS_TO_TICKS(200)    /* 5000000   = 0x004C4B40 ->   5 Hz */

#define DEFAULT_DUTY   50                  /* duty cycle at reset [%]          */

void PWM_init(uint8_t timer_num, uint8_t led, uint32_t period_ticks, uint8_t duty);
void PWM_set_duty(uint8_t timer_num, uint8_t duty);
uint8_t PWM_get_duty(uint8_t timer_num);
void PWM_match0(uint8_t timer_num);   /* called by TIMERx_IRQHandler on MR0 */
void PWM_match1(uint8_t timer_num);   /* called by TIMERx_IRQHandler on MR1 */

void handle_KEY1(void);               /* next brightness: 25 -> 50 -> 75 -> 100 -> 25 ... */

#endif
