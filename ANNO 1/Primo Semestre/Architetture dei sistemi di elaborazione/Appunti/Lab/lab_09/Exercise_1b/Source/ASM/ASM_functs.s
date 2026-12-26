;----------------------------------------------------------------------------
; Lab 09 - LFSR a 8 bit
;
; unsigned char lfsr_step(unsigned char current_state,
;                         unsigned char taps,
;                         int *output_bit);
;
; AAPCS:  R0 = current_state   R1 = taps   R2 = output_bit (indirizzo)
;         valore di ritorno in R0 (nuovo stato)
; Usa solo R0-R3 e R12 (registri scratch per l'AAPCS): nessun registro da
; salvare sullo stack, e' una funzione foglia (non chiama altre funzioni),
; quindi LR non viene toccato e si ritorna con BX LR.
;----------------------------------------------------------------------------

				AREA asm_functions, CODE, READONLY
				EXPORT lfsr_step

lfsr_step		FUNCTION
				AND   r0, r0, #0xFF        ; per sicurezza: tengo solo 8 bit
				AND   r1, r1, #0xFF

				; 1) bit di uscita = vecchio LSB dello stato -> *output_bit
				AND   r3, r0, #1
				STR   r3, [r2]             ; int a 32 bit -> STR (non STRB)

				; 2) bit di feedback = XOR dei bit dello stato nelle posizioni tap
				;    = parita' di (state AND taps)
				AND   r12, r0, r1          ; r12 = soli bit "tappati"
				MOV   r3, #0               ; r3 = parita' (feedback)
parity_loop
				LSRS  r12, r12, #1         ; C = bit uscito, Z = 1 se r12 == 0
				EORCS r3, r3, #1           ; se il bit era 1 inverto la parita'
				BNE   parity_loop          ; EORCS non tocca i flag: Z e' di LSRS

				; 3) nuovo stato = (state >> 1) | (feedback << 7)
				LSR   r0, r0, #1
				ORR   r0, r0, r3, LSL #7

				BX    lr
				ENDFUNC

				END
