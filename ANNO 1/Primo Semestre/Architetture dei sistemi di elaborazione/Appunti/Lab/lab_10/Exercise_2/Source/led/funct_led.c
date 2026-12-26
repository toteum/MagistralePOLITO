/*********************************************************************************************************
**--------------File Info---------------------------------------------------------------------------------
** File name:           funct_led.c
** Descriptions:        High level led management functions
**                      Lab 10: LED_On / LED_Off use FIOSET / FIOCLR instead of
**                      "FIOPIN |= ..." (read-modify-write). A single write is atomic,
**                      so two ISRs that drive different LEDs (e.g. TIMER2 and TIMER3)
**                      can never overwrite each other's LED.
** Correlated files:    lib_led.c, led.h
**--------------------------------------------------------------------------------------------------------
*********************************************************************************************************/

#include "LPC17xx.h"
#include "led.h"

#define LED_NUM     8                   /* Number of user LEDs                */
const unsigned long led_mask[] = { 1UL<<0, 1UL<<1, 1UL<<2, 1UL<< 3, 1UL<< 4, 1UL<< 5, 1UL<< 6, 1UL<< 7 };

extern volatile unsigned char led_value;

/*----------------------------------------------------------------------------
  Function that turns on requested LED (num = 0..7, see D4..D11 in led.h)
 *----------------------------------------------------------------------------*/
void LED_On(unsigned int num) {
	if (num >= LED_NUM) return;
	LPC_GPIO2->FIOSET = led_mask[num];
	led_value = LPC_GPIO2->FIOPIN;
}

/*----------------------------------------------------------------------------
  Function that turns off requested LED
 *----------------------------------------------------------------------------*/
void LED_Off(unsigned int num) {
	if (num >= LED_NUM) return;
	LPC_GPIO2->FIOCLR = led_mask[num];
	led_value = LPC_GPIO2->FIOPIN;
}

/*----------------------------------------------------------------------------
  Function that outputs value to LEDs (bit i -> LED i)
 *----------------------------------------------------------------------------*/
void LED_Out(unsigned int value) {
	int i;
	for (i = 0; i < LED_NUM; i++) {
		if (value & (1<<i)) {
			LED_On(i);
		} else {
			LED_Off(i);
		}
	}
	led_value = LPC_GPIO2->FIOPIN;
}

/*----------------------------------------------------------------------------
  Function that outputs value to LEDs in reverse order (bit i -> LED 7-i)
 *----------------------------------------------------------------------------*/
void LED_Out_reverse(unsigned int value) {
	int i;
	for (i = 0; i < LED_NUM; i++) {
		if (value & (1<<i)) {
			LED_On(LED_NUM-i-1);
		} else {
			LED_Off(LED_NUM-i-1);
		}
	}
	led_value = LPC_GPIO2->FIOPIN;
}

/*----------------------------------------------------------------------------
  Function that power on ALL led
 *----------------------------------------------------------------------------*/
void LED_OnAll(void) {
	LPC_GPIO2->FIOSET = 0xFF;
	led_value = LPC_GPIO2->FIOPIN;
}

/*----------------------------------------------------------------------------
  Function that power down ALL led
 *----------------------------------------------------------------------------*/
void LED_OffAll(void) {
	LPC_GPIO2->FIOCLR = 0xFF;
	led_value = LPC_GPIO2->FIOPIN;
}

/*----------------------------------------------------------------------------
  Function that shows value on LEDs from_led_num..to_led_num
 *----------------------------------------------------------------------------*/
void LED_Out_Range(unsigned int value, unsigned char from_led_num, unsigned char to_led_num) {
	int i;
	int j;
	if (to_led_num < from_led_num || to_led_num >= LED_NUM) return;

	for (i = from_led_num, j = 0; i <= to_led_num; i++, j++) {
		if (value & (1<<j)) {
			LED_On(i);
		} else {
			LED_Off(i);
		}
	}
	led_value = LPC_GPIO2->FIOPIN;
}
