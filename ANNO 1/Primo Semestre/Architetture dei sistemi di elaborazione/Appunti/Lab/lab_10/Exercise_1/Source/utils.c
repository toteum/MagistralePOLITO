#include "utils.h"

/* Ritardo attivo: ciclo for vuoto. Il contatore e' volatile, altrimenti
   il compilatore lo eliminerebbe. */
void delay(unsigned int n) {
	volatile unsigned int i;
	for (i = 0; i < n; i++);
}
