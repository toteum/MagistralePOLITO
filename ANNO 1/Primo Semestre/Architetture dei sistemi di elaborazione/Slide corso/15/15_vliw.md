---
marp: true
theme: default
paginate: true
footer: "E. Sanchez – Politecnico di Torino · ASE – 2026/27"
style: |
  section { font-size: 26px; }
  section.lead { text-align: center; justify-content: center; }
  table { font-size: 20px; margin: 0 auto; }
  th { background: #e8e8e8; }
  pre { font-size: 24px; }
---

<!-- _class: lead -->
<!-- _paginate: false -->

# VLIW PROCESSORS

Politecnico di Torino
Dipartimento di Automatica e Informatica

E. Sanchez

---

# Introduction

Superscalar processor evolution led to complex processors composed of several functional units, and all the logic for

- detecting and managing dependencies
- dynamic scheduling
- branch prediction and speculation.

This significantly increased the complexity of processors.

Alternative approaches have also been investigated, including VLIWs.

---

# VLIW processors

Long Instruction Word (LIW) and Very Long Instruction Word (VLIW) processors have long instructions encoding several operations, which are issued in parallel.

The hardware includes as many functional units as the operations in a single instruction.

VLIW processors are relatively common for embedded applications (in particular for signal processing and graphics, e.g., DSP).

---

# Basic characteristics

- **More complex software**
  - It is up to the compiler to decide which instructions to pack together, exploiting parallelism, unrolling loops, scheduling code across basic blocks, etc.
- **Simpler hardware**
  - In a VLIW processor, the hardware does not perform any check on possible dependencies among instructions (this task is completely left to the compiler). This significantly simplifies the processor.

---

# Stalls

When an operation requires stalling (e.g., due to a cache miss) the whole instruction packet is stalled, in order to preserve the flow decided by the compiler.

---

# VLIW example

Consider a VLIW processor that in every clock cycle can issue:

- two memory references
- two FP operations
- one integer operation or branch.

Which is the processor behavior on the following loop-based example?

The branch delay slot is not considered.

---

# Example

```
loop: fld    f0, 0(x1)
      fadd.d f4, f0, f2
      fsd    f4, 0(x1)
      addi   x1, x1, -8
      bne    x1, x2, loop
```

---

# Solution

| Memory reference 1 | Memory reference 2 | FP operation 1 | FP operation 2 | Integer operation/branch |
|---|---|---|---|---|
| fld f0,0(x1) | fld f6,-8(x1) | | | |
| fld f10,-16(x1) | fld f14,-24(x1) | | | |
| fld f18,-32(x1) | fld f22,-40(x1) | fadd.d f4,f0,f2 | fadd.d f8,f6,f2 | |
| fld f26,-48(x1) | | fadd.d f12,f0,f2 | fadd.d f16,f14,f2 | |
| | | fadd.d f20,f18,f2 | fadd.d f24,f22,f2 | |
| fsd f4,0(x1) | fsd f8,-8(x1) | fadd.d f28,f26,f24 | | |
| fsd f12,-16(x1) | fsd f16,-24(x1) | | | addi x1,x1,-56 |
| fsd f20,24(x1) | fsd f24,16(x1) | | | |
| fsd f28,8(x1) | | | | bne x1,x2,Loop |

---

# Solution

The code containing **7** iterations is executed in **9** clock cycles, corresponding to **1.29** cycles per vector element.

On average, **2.5** operations per clock cycle are executed.

The efficiency (percentage of available slots containing an operation) is about **50%**.

The number of required FP registers is **15**, compared with **3** for the normal pipelined processor, **5** for the unrolled version, and **6** for the superscalar one.

---

# Instruction size

In our example we have 5 functional units.

To control each functional unit, we need 16 to 24 bits.

Therefore, the length of an instruction is from 80 to 120 bits.

---

# Advantages

A VLIW processor does not require the hardware for choosing the instructions to be executed in parallel (i.e., for detecting dependencies).

---

# Limitations

The performance that can be attained by a multiple-issue processor is limited by

- inherent limitations of ILP in programs
- difficulties in building the hardware
- limitations specific to a superscalar or VLIW processor.

---

# Limitations in the inherent ILP

It is difficult to find a sufficient number of independent instructions that can be executed in parallel.

This is even more difficult due to pipelined functional units, having a latency greater than 1.

In general, to avoid any stall we need to find a number of independent operations roughly equal to

**average pipeline depth × number of functional units.**

With 5 functional units, and an average pipeline depth of 4 clock cycles, we need as many as 20 independent operations to avoid stalls.

---

# Hardware cost

By increasing the number of functional units, there is also an increase in the bandwidth towards the register file and the memory.

This means increasing the hardware complexity and possibly decreasing the performance.

---

# Memory access

In VLIW processors, access to memory is often a bottleneck, since the required bandwidth is higher, and stalls due to cache misses cause a stall on the whole processor (all functional units are synchronized by the execution order decided by the compiler).

---

# Memory access solutions

Possible solutions are

- memory interleaving
- multiport memories
- multiple access per clock cycle memories.

---

# Code size

It is much larger for VLIW processors, mainly due to two factors:

- loops are intensively unrolled to extract more parallelism
- the empty slots in instruction encoding.

Sometimes instructions are compressed in memory and expanded when loaded to the processor.

---

# Binary Code Compatibility

Any change in the implementation of a VLIW processor (e.g., changing the latency of a functional unit) requires recompiling the code.

This is a major disadvantage with respect to superscalar processors, which can easily be made binary compatible with their previous versions.

Object code translation or emulation will possibly solve this problem in the future.

---

# Examples

- Trimedia TM32
- Transmeta Crusoe.

---

# Trimedia TM32

It is intended for media applications (e.g., MPEG compression and decompression).

It was developed by NXP (formerly Philips Semiconductors).

Every instruction contains five operations.

The processor

- is completely statically scheduled
- does not detect hazards.

---

# Transmeta Crusoe

It is intended for the low-power market (mobile PCs and mobile Internet appliances).

It guarantees instruction set compatibility with the x86 instruction set (a software system translates from the x86 instruction set to the Crusoe one).

Instructions come in two sizes:

- 64 bits (2 operations)
- 128 bits (4 operations).

The processor includes:

- a 6-stage pipeline for integer instructions
- a 10-stage pipeline for FP instructions.

---

# Other VLIW architectures

- SHARC (by Analog Devices)
- C6000 (by TI)
- ST200 (by STMicroelectronics).

---

# EPIC

EPIC (Explicitly Parallel Instruction Computing) is the definition for the architecture of some HP and Intel processors introduced in the late 90s, such as Itanium.

It combines ideas from VLIWs with a higher degree of flexibility, like in superscalar processors.

The EPIC architecture got some success in the area of high-end processors (e.g., for servers).

---

# Classification (I)

Processing instructions in parallel requires three major tasks:

1. checking dependencies between instructions to determine which instructions can be grouped together for parallel execution
2. assigning instructions to the functional units on the hardware
3. determining when instructions are initiated together.

These three tasks can each be assigned to the compiler or to the processor.

---

# Classification (II)

| | Grouping | Fn unit asgn | Initiation |
|---|---|---|---|
| **Superscalar** | Hardware | Hardware | Hardware |
| **EPIC** | Compiler | Hardware | Hardware |
| **Dynamic VLIW** | Compiler | Compiler | Hardware |
| **VLIW** | Compiler | Compiler | Compiler |

---

# Classification (III)

| Common name | Issue structure | Hazard detection | Scheduling | Distinguishing characteristic | Examples |
|---|---|---|---|---|---|
| Superscalar (static) | Dynamic | Hardware | Static | In-order execution | Mostly in the embedded space: MIPS and ARM, including the Cortex-A53 |
| Superscalar (dynamic) | Dynamic | Hardware | Dynamic | Some out-of-order execution, but no speculation | None at the present |
| Superscalar (speculative) | Dynamic | Hardware | Dynamic with speculation | Out-of-order execution with speculation | Intel Core i3, i5, i7; AMD Phenom; IBM Power 7 |
| VLIW/LIW | Static | Primarily software | Static | All hazards determined and indicated by compiler (often implicitly) | Most examples are in signal processing, such as the TI C6x |
| EPIC | Primarily static | Primarily software | Mostly static | All hazards determined and indicated explicitly by the compiler | Itanium |
