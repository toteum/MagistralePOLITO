#include "utils.h"

/* Ritardo attivo: ciclo for vuoto. Il contatore e' volatile, altrimenti
   il compilatore (ottimizzazione -O1) eliminerebbe il ciclo. */
void delay(unsigned int n) {
	volatile unsigned int i;
	for (i = 0; i < n; i++);
}
