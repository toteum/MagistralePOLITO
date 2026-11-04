---
marp: true
theme: default
paginate: true
size: 16:9
style: |
  section { font-size: 26px; }
  section h1 { color: #1f3a8a; }
  pre, code { font-size: 0.72em; }
  table { font-size: 0.7em; }
  .small { font-size: 0.7em; }
---

# ARM Cortex-A8
# Intel Core i7

Politecnico di Torino
Dipartimento di Automatica e Informatica
E. Sanchez

---

# ARM Cortex-A8

- Introdotto da ARM nel 2005, è il primo processore che supporta l'architettura **ARMv7-A**
- Primo processore ARM **superscalare**, ad alta frequenza: da 600 MHz a 1 GHz
- Usato nei PMD (*Personal Mobile Device*): smartphone e tablet

**Caratteristiche principali**
- Dual issue
- Staticamente schedulato
- Dynamic issue detection
- Branch prediction dinamica a due livelli con BTB

---

# A8 pipeline

**Stadi:** F0 F1 F2 | D0 D1 D2 D3 D4 | E0 E1 E2 E3 E4 E5

**Penalità di branch misprediction = 13 cicli**

- **Instruction fetch:** AGU → RAM + TLB, BTB / GHB / RS → coda di fetch a 12 entry
- **Instruction decode:** 2 istruzioni per ciclo
- **Instruction execute e load/store:** register file architetturale →
  - ALU/MUL pipe 0 (con BP update)
  - ALU pipe 1 (con BP update)
  - LS pipe 0 o 1 (con BP update)

---

# Decode unit

| D0 | D1 | D2 | D3 | D4 |
|----|----|----|----|----|
| Early Dec | Dec/seq | Dec queue read/write | Scoreboard + issue logic | RegFile ID remap |
| Early Dec | Dec | Dec queue read/write | Scoreboard + issue logic | RegFile ID remap |

---

# Execution unit

| Stadio | E0 | E1 | E2 | E3 | E4 | E5 |
|---|---|---|---|---|---|---|
| **ALU/multiply pipe 0** | Shft | ALU + flags | Sat | BP update | WB | |
| (ramo MUL) | MUL 1 | MUL 2 | MUL 3 | ACC | WB | |
| **ALU pipe 1** | Shft | ALU + flags | Sat | BP update | WB | |
| **Load/store pipe 0 o 1** | ALU | LS pipeline | LS pipeline | LS pipeline | WB | |

INST 0 e INST 1 → register file architetturale; write back dei registri interi al termine.

---

# Pipeline stalls

- **Structural hazards**
  - 2 istruzioni nello stesso issue packet usano la stessa unità funzionale
- **Data hazards**
  - Evitarli è compito del compilatore
- **Control hazards**
  - Misprediction penalty: 13 cc

---

# A8 performance

Grafico: cicli per istruzione (CPI) sui benchmark SPEC INT, scomposti in:
Ideal CPI, Pipeline stalls/istruzione, L1 stalls/istruzione, L2 stalls/istruzione.

| Benchmark | CPI totale (circa) |
|---|---|
| gzip | 1.7 |
| vpr | 2.1 |
| gcc | 2.0 |
| **mcf** | **5.2** (massimo, dominato da stall L2) |
| crafty | 2.05 |
| parser | 1.7 |
| eon | 3.2 |
| perlbmk | 2.0 |
| gap | 1.85 |
| vortex | 2.4 |
| bzip2 | 1.6 |

L'Ideal CPI è circa 0.5 (dual issue).

---

# Intel Core i7

- Processore Intel **x86-64** a 64 bit, introdotto nel 2008
- Core superscalare con **esecuzione out-of-order** e **speculazione**
- Distribuito come dispositivo multicore per desktop e laptop
- 3 livelli di cache
- 45 nm
- ~730 milioni di transistor
- Frequenze elevate: 2.66 GHz – 3.20 GHz

---

# i7 pipeline details

Il processore i7 supporta istruzioni x86 decodificabili da 1 a 17 byte.

- Profondità totale della pipeline: **14 stadi**
- Fino a **4 istruzioni** emesse per ciclo di clock
- Branch misprediction: **15 cicli**
- **48** load buffer e **32** store buffer
- **6** unità funzionali indipendenti
- Fino a 6 issue di istruzioni nello stesso ciclo
- **ROB** da 128 entry
- **Reservation Stations** da 36 entry

---

# Intel Core i7 pipeline

- **Fetch:** I-cache 32 KB (4-way), I-TLB 128 entry (4-way), pre-decode a 16 byte + macro-op fusion, instruction queue a 18 entry
- **Decode:** 1 decoder complesso (con microcode) + 3 decoder semplici; micro-op loop stream detect buffer a 28 entry
- **Rename/Retire:** register alias table e allocator, ROB 128 entry, retirement register file
- **Scheduler:** reservation station a 36 entry
- **Unità:** 3 ALU/shift (con SSE shuffle e FMUL/FDIV a 128 bit), load address, store address, store data, memory order buffer
- **Memoria:** D-cache 32 KB dual-ported (8-way), D-TLB 64 entry (4-way), L2 TLB 512 entry (4-way), L2 unificata 256 KB (8-way), L3 condivisa e inclusiva 8 MB (16-way), uncore arbiter

---

# Processor performance

**CPI medio = 0.83**

Valori approssimativi dal grafico (SPEC CPU):

| Benchmark | CPI | Benchmark | CPI |
|---|---|---|---|
| Perlbench | 0.65 | Milc | 0.71 |
| Bzip2 | 0.76 | Namd | 0.59 |
| Gcc | 1.13 | Dealii | 0.82 |
| **Mcf** | **2.65** | Soplex | 1.23 |
| Gobmk | 1.06 | Povray | 0.76 |
| Hmmer | 0.61 | Lbm | 0.89 |
| Sjeng | 0.85 | Sphinx3 | 0.74 |
| Libquantum | 0.38 | | |
| H264ref | 0.57 | | |
| **Omnetpp** | **2.12** | | |
| Astar | 1.13 | | |
| Xalancbmk | 0.80 | | |

---

# Wasted work information

**Alcuni programmi sprecano dal 25% al 40% del lavoro a causa di branch prediction errate**

| Benchmark | Lavoro sprecato | Benchmark | Lavoro sprecato |
|---|---|---|---|
| Perlbench | ~11% | Milc | ~1% |
| Bzip2 | ~24% | Namd | ~11% |
| Gcc | ~15% | Dealii | ~12% |
| **Mcf** | **~38%** | Soplex | ~23% |
| Gobmk | ~32% | Povray | ~25% |
| Hmmer | ~5% | Lbm | ~1% |
| Sjeng | ~25% | Sphinx3 | ~10% |
| Libquantum | ~1% | | |
| H264ref | ~5% | | |
| Omnetpp | ~22% | | |
| **Astar** | **~38%** | | |
| Xalancbmk | ~7% | | |

---

# Confronto i7 920 / ARM A8 / Intel Atom 230

| Caratteristica | Intel i7 920 | ARM A8 | Intel Atom 230 |
|---|---|---|---|
| Core | 4 core, ognuno con FP | 1 core, no FP | 1 core, con FP |
| Clock | 2.66 GHz | 1 GHz | 1.66 GHz |
| TDP | 130 W | 2 W | 4 W |
| Package | 1366-pin BGA | 522-pin BGA | 437-pin BGA |
| TLB | 2 livelli, 4-way; 128 I / 64 D; 512 L2 | 1 livello, fully assoc.; 32 I / 32 D | 2 livelli, 4-way; 16 I / 16 D; 64 L2 |
| Cache | 3 livelli: 32 KB/32 KB, 256 KB, 2–8 MB | 2 livelli: 16/16 o 32/32 KB, 128 KB–1 MB | 2 livelli: 32/24 KB, 512 KB |
| Banda memoria di picco | 17 GB/s | 12 GB/s | 8 GB/s |
| Peak issue rate | 4 ops/clock con fusion | 2 ops/clock | 2 ops/clock |
| Scheduling | Speculativo out-of-order | In-order, dynamic issue | In-order, dynamic issue |
| Branch prediction | Due livelli | Due livelli, BTB 512 entry, 4K global history, return stack 8 entry | Due livelli |

---

# Pipelined processors
# Example 1

E. Sanchez

---

# Example 1: testo

```c
for (i = 0; i < 100; i++) {
    Y[i] = X[i]^2 + X[i] / Z[i];
}
```

X[i] e Z[i] contengono 100 numeri FP, già salvati in memoria, con Z[i] ≠ 0.

Processore **RISC-V RV32G**, operazioni FP in singola precisione:

- ALU intera: 1 clock cycle
- Memoria dati: 1 clock cycle
- Moltiplicatore FP: pipelined, 4 stadi
- Unità aritmetica FP: pipelined, 2 stadi
- Divisore FP: **non** pipelined, 4 clock cycle
- Branch delay slot: 2 clock cycle (disabilitato)
- Forwarding abilitato

---

# Example 1: richieste

1. Scrivere un programma assembly per RISC-V RV32G con estensioni FP che esegua lo pseudo-codice
2. Mostrare il timing del programma basato su loop e calcolare quanti cicli impiega
3. Usando **tutte le tecniche di ottimizzazione statica**, riscrivere il codice per eliminare il maggior numero di data hazard
4. Mostrare il timing del nuovo programma ottimizzato e calcolare quanti clock cycle impiega

---

# 1) Programma assembly

```asm
#******** RISCV RV32G PROGRAM ****************
# STATIC OPTIMIZATION EXAMPLE
# for (i = 0; i < 100; i++) {
#   Y[i] = x[i]^2 + x[i] / z[i];
# }  // Z[i] != 0
.data
vect1: .word 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 ...
vect2: .word 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 ...
vect3: .word 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 ...
.text
MAIN: addi x1, x0, 100
      la   x2, vect1
      la   x3, vect2
      la   x4, vect3
loop: flw    f1, 0(x2)
      flw    f2, 0(x3)
      fmul.s f3, f1, f1
      fdiv.s f4, f1, f2
      fadd.s f5, f3, f4
      fsw    f5, 0(x4)
      addi   x2, x2, 4
      addi   x3, x3, 4
      addi   x4, x4, 4
      addi   x1, x1, -1
      bnez   x1, loop
      nop
```

---

# 2) Timing: parte iniziale (MAIN)

La pseudo-istruzione `la` si espande in `auipc` + `addi`.

| Istruzione | CC |
|---|---|
| `addi x1, x0, 100` | 5 |
| `auipc x2, 0x10000` | 1 |
| `addi x2, x2, -4` | 1 |
| `auipc x3, 0x10000` | 1 |
| `addi x3, x3, 338` | 1 |
| `auipc x4, 0x10000` | 1 |
| `addi x4, x4, 780` | 1 |
| **Totale** | **11** |

(`la` = 2 cc ciascuna, il primo `addi` = 5 cc per il riempimento della pipeline.)

---

# 2) Timing del loop (non ottimizzato)

Legenda: F D E M W = stadi; `X` = fmul; `A` = fadd; `d` = attesa divisore; `s` = stall

```text
                       CC
loop: flw f1,0(x2)     F D E M W                      1
      flw f2,0(x3)       F D E M W                    1
      fmul.s f3,f1,f1      F D X X X X M W            4
      fdiv.s f4,f1,f2        F D d d d d M W          1
      fadd.s f5,f3,f4          F D s s s A A M W      2
      fsw f5,0(x4)               F s s s D E s M W    1
      addi x2,x2,4                 F D s E M W        1
      addi x3,x3,4                   F s D E M W      1
      addi x4,x4,4                       F D E M W    1
      addi x1,x1,-1                        F D E M W  1
      bnez x1,loop                           F s D E M W   2
      brn+1                                      F D - - -  1
```

Il branch delay slot è disabilitato: dopo `bnez` c'è 1 ciclo di penalità (`brn+1`).

---

# 2) Conteggio cicli (non ottimizzato)

Ogni iterazione costa:

`1+1+4+1+2+1+1+1+1+1+(2+1) = 17 cc`

L'ultima iterazione non paga il ciclo di branch (16 cc).

```text
MAIN:                      11
loop (99 iterazioni):      17 x 99 = 1683
ultima iterazione:         16
                         ------
                          1710 (+1)  clock cycle
```

> Nota: nelle slide originali il totale è riportato come "1710 + 16 + 1" (la riga è ambigua dopo l'OCR). Il conto sopra segue 11 + 17·99 + 16 = 1710.

---

# 3) Ottimizzazione statica: instruction scheduling

Si riordinano le istruzioni per riempire gli stalli (`addi x2` spostata dopo `fdiv`, `addi x3/x4` dopo `fsw`):

```asm
.text
MAIN: addi x1, x0, 100
      la   x2, vect1
      la   x3, vect2
      la   x4, vect3
loop: flw    f1, 0(x2)
      flw    f2, 0(x3)
      fmul.s f3, f1, f1
      fdiv.s f4, f1, f2
      addi   x2, x2, 4
      fadd.s f5, f3, f4
      fsw    f5, 0(x4)
      addi   x3, x3, 4
      addi   x4, x4, 4
      ...
```

---

# 3) Timing del loop riordinato

```text
                       CC
loop: flw f1,0(x2)     F D E M W                    1
      flw f2,0(x3)       F D E M W                  1
      fmul.s f3,f1,f1      F D X X X X M W          4
      fdiv.s f4,f1,f2        F D d d d d M W        1
      addi x2,x2,4             F D E M W            0
      fadd.s f5,f3,f4            F D s s A A M W    2
      fsw f5,0(x4)                 F s s D E s M W  1
      addi x3,x3,4                   F D s E M W    1
      addi x4,x4,4                     F s D E M W  1
```

Il loop passa da 17 a **12 cc** per iterazione.

---

# 4) Loop unrolling (4 iterazioni)

`x1` inizializzato a **25** (100 / 4). Il corpo contiene 4 copie delle operazioni, con `addi x2` e `addi x3` interposte per riempire gli stalli:

```asm
MAIN: addi x1, x0, 25
      la x2, vect1 ; la x3, vect2 ; la x4, vect3
loop: flw f1,0(x2) ; flw f2,0(x3)
      fmul.s f3,f1,f1 ; fdiv.s f4,f1,f2
      addi x2,x2,4
      fadd.s f5,f3,f4 ; fsw f5,0(x4)
      addi x3,x3,4 ; addi x4,x4,4
      (... ripetuto 4 volte ...)
      addi x1,x1,-1
      bnez x1,loop
      nop
```

Costo per iterazione: 11 / 12 / 12 / 12 / 15 cc (blocchi successivi).

Totale: `11 + 51 x 24 + 51 = 1286 cc`

---

# 4) Unrolling con register renaming/offset

Si usano offset (`4(x2)`, `8(x2)`, `12(x2)`) e un solo aggiornamento dei puntatori (`addi x2,x2,16`, ecc.):

```asm
loop: flw f1,0(x2)  ; flw f2,0(x3)  ; fmul.s ; fdiv.s ; fadd.s ; fsw f5,0(x4)
      flw f1,4(x2)  ; flw f2,4(x3)  ; fmul.s ; fdiv.s ; fadd.s ; fsw f5,4(x4)
      flw f1,8(x2)  ; flw f2,8(x3)  ; fmul.s ; fdiv.s ; fadd.s ; fsw f5,8(x4)
      flw f1,12(x2) ; flw f2,12(x3) ; fmul.s ; fdiv.s
      addi x2,x2,16
      fadd.s f5,f3,f4
      fsw f5,12(x4)
      addi x3,x3,16
      addi x1,x1,-1
      addi x4,x4,16
      bnez x1,loop
      nop
```

Costi per blocco: 11 / 10 / 10 / 10 / 15 / 1

Totale: `11 + (45 x 24) + 45 = 1136 cc`

---

# 4) Branch delay slot abilitato

Con il delay slot attivo, `addi x4,x4,16` viene spostata **dopo** `bnez` (nel delay slot), eliminando la penalità del branch:

```asm
      ...
      fsw    f5, 12(x4)
      addi   x1, x1, -1
      addi   x3, x3, 16
      bnez   x1, loop
      addi   x4, x4, 16      # nel branch delay slot
      nop
```

Costi per blocco: 11 / 10 / 10 / 10 / 14 / 1

Totale: **`11 + (44 x 25) + 1 = 1112 cc`**

---

# Riepilogo Example 1

| Versione | Cicli totali |
|---|---|
| Loop base (non ottimizzato) | ~1710 |
| Unrolling x4, puntatori incrementati ogni copia | 1286 |
| Unrolling x4 con offset | 1136 |
| Unrolling x4 + branch delay slot | **1112** |
