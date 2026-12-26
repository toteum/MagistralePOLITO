/*----------------------------------------------------------------------------
 * Lab 10 - Exercise 1: software PWM with TIMER2 and TIMER3
 *----------------------------------------------------------------------------*/
#include "LPC17xx.h"
#include "functions.h"

typedef struct {
	uint8_t  led;        /* LED driven by this timer      */
	uint32_t period;     /* MR1 [ticks]                   */
	uint8_t  duty;       /* duty cycle [%]                */
} pwm_t;

static pwm_t pwm[4];     /* indexed by timer number        */

/* brightness levels of the lab tables */
static const uint8_t levels[] = { 25, 50, 75, 100 };
#define N_LEVELS (sizeof(levels) / sizeof(levels[0]))
static volatile unsigned int level_idx = 1;   /* 50% at reset */

/*----------------------------------------------------------------------------
 * PWM_init: MR1 = period (interrupt + reset), MR0 = duty * period / 100
 * The timer is NOT started: call enable_timer() afterwards.
 *----------------------------------------------------------------------------*/
void PWM_init(uint8_t timer_num, uint8_t led, uint32_t period_ticks, uint8_t duty)
{
	pwm[timer_num].led    = led;
	pwm[timer_num].period = period_ticks;

	/* MR1: end of the period -> LED ON and TC restarts from 0 */
	init_timer(timer_num, 0, 1, CONTROL_INTERRUPT | CONTROL_RESET, period_ticks);
	/* MR0: end of the ON phase -> LED OFF */
	init_timer(timer_num, 0, 0, CONTROL_INTERRUPT, 0);
	PWM_set_duty(timer_num, duty);

	LED_On(led);          /* TC = 0: the period starts with the ON phase */
}

/*----------------------------------------------------------------------------
 * PWM_set_duty: can be called while the timer runs.
 *   MR0 = period * duty / 100
 *   duty = 100% -> MR0 = MR1: the MR0 interrupt is disabled, so the LED is
 *                  never switched off (T_off = 0)
 *----------------------------------------------------------------------------*/
void PWM_set_duty(uint8_t timer_num, uint8_t duty)
{
	pwm_t *p = &pwm[timer_num];

	if (duty > 100) duty = 100;
	p->duty = duty;

	set_match_value(timer_num, 0, (p->period * duty) / 100u);

	if (duty >= 100) {
		set_match_control(timer_num, 0, CONTROL_NULL);       /* no OFF event */
		LED_On(p->led);
	} else {
		set_match_control(timer_num, 0, CONTROL_INTERRUPT);
	}
}

uint8_t PWM_get_duty(uint8_t timer_num)
{
	return pwm[timer_num].duty;
}

void PWM_match0(uint8_t timer_num)
{
	LED_Off(pwm[timer_num].led);
}

void PWM_match1(uint8_t timer_num)
{
	LED_On(pwm[timer_num].led);
}

/*----------------------------------------------------------------------------
 * KEY1 (debounced in the RIT handler): next brightness level, same duty
 * cycle on both LEDs so that they can be compared.
 *----------------------------------------------------------------------------*/
void handle_KEY1(void)
{
	level_idx = (level_idx + 1) % N_LEVELS;
	PWM_set_duty(TIMER2, levels[level_idx]);
	PWM_set_duty(TIMER3, levels[level_idx]);
}
