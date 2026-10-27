---
marp: true
theme: default
paginate: true
footer: "E. Sanchez – Politecnico di Torino · ASE – 2026/27"
style: |
  section {
    font-size: 26px;
  }
  section.title {
    text-align: center;
    justify-content: center;
  }
  section.title h1 {
    font-size: 56px;
  }
  table {
    font-size: 20px;
    margin: 0 auto;
  }
  code {
    font-size: 0.9em;
  }
---

<!-- _class: title -->
<!-- _paginate: false -->

# Hardware-based Speculation

Politecnico di Torino
Dipartimento di Automatica e Informatica

E. Sanchez

---

# Introduction

Hardware-based speculation is a technique for reducing the effects of control dependences in a processor implementing dynamic scheduling.

If a processor supports branch prediction with dynamic scheduling, it fetches and issues instructions, as if the branch prediction was always correct.

If a processor supports hardware-based speculation, it also **executes** them.

---

# Hardware-based speculation

It combines three ideas:

- Dynamic branch prediction
- Dynamic scheduling
- Speculation

In such a way, the processor implements **data flow execution**: operations execute as soon as their operands are available.

---

# Examples

The following processors implement hardware-based speculation resorting to Tomasulo's architecture:

- PowerPC 603/604/G3/G4
- MIPS R10000/R12000
- Intel Pentium II/III/4
- Alpha 21264
- AMD K5/K6/Athlon
- ARM Cortex-A9

---

# Architecture

The basic Tomasulo's architecture is adopted, extending it to support speculation.

There are two different steps in instruction execution:

- the computation of results and their bypassing to other instructions
- the update of register file and memory, which is only performed when the instruction is no longer speculative (**instruction commit**); in this way, **in-order commitment** is implemented.

---

# ReOrder Buffer (ROB)

It is the data structure containing the instruction results while the instruction didn't commit yet.

It provides additional virtual registers and integrates the store buffer existing in the original Tomasulo's architecture.

---

# ROB and register file

In Tomasulo's architecture, already computed results are read from the register file.

With speculation, data may be read

- from the ROB, if the producing instruction didn't commit yet
- from the register file, otherwise.

---

# ROB fields

Each entry in the ROB has four fields:

- **Instruction type**: branch, store, or register
- **Destination**: register number, or memory address
- **Value**: contains the value when the instruction has completed but still didn't commit
- **Ready**: indicates whether the instruction completed its execution.

---

# Architecture

<!-- Figure in the original slide: block diagram of Tomasulo's architecture with ROB.
     Replace the list below with an image if desired, e.g. ![w:900](architecture.png) -->

*Block diagram (figure in the original slides) — main components:*

- **Instruction unit** → **Instruction queue**
- Load-store operations → **Address unit** → **Load buffers** → **Memory unit**
- Floating-point operations → **Reservation stations** → **FP adders** / **FP multipliers**
- **FP registers** (operand buses to the reservation stations)
- **Reorder buffer** (receives results from the CDB, supplies Reg # / Data to the FP registers, and store address / store data to the memory unit)
- **Common data bus (CDB)** connecting FP adders, FP multipliers and load data to reservation stations and ROB

---

# Instruction Execution Steps

1. Issue
2. Execute
3. Write result
4. Commit

---

# Issue (or Dispatch) Step

- An instruction is extracted from the instruction queue if there is
  - an empty reservation station **and**
  - an empty slot in the reorder buffer.

  If this is not the case, the instruction issue is stalled.
- The operands for the instruction are sent to the reservation station, if they are in the register file or in the reorder buffer.
- The number of the reorder buffer entry for the instruction is sent to the reservation station to tag the instruction (and its results, when they will be written on the CDB).

---

# Execute Step

- The instruction is executed as soon as all the required operands are available.
- This avoids any RAW hazard.
- Operands are possibly taken from the CDB as soon as another instruction produces them.
- The length of this step varies depending on the instruction type (e.g., 2 for load instructions, 1 for integer instructions, different values for FP instructions).

---

# Write Result Step

- As soon as it is available, the result is put on the CDB (together with the tag identifying the instruction) and sent to the ReOrder Buffer.
- Any reservation station waiting for the result reads it.
- The reservation station entry is marked as available.

---

# Commit (or Completion) Step

The reorder buffer is ordered according to instructions' original order.

As soon as one instruction reaches the head of the buffer

- if it is a mispredicted branch, the buffer is flushed, and the execution is restarted with the correct successor of the instruction
- otherwise, the result is written in the register or in memory (in case of a store)
- in both cases, the reorder buffer entry is marked as free.

The reorder buffer is implemented as a **circular buffer**.

---

# WAW and WAR hazards

They can not arise, since dynamic renaming is implemented and memory updating occurs in-order (i.e., when a store reaches the top of the ROB).

---

# RAW hazards through memory

They are prevented by

- enforcing the program order while computing the effective address of a load wrt all earlier store instructions, and
- avoiding a load to initiate its second step if any active ROB entry occupied by a store has a Destination field matching the A field of the load.

---

# Example

Let's consider the following code:

```
fld    f6,32(x2)
fld    f2,44(x3)
fmul.d f0,f2,f4
fsub.d f8,f2,f6
fdiv.d f0,f0,f6
fadd.d f6,f8,f2
```

Assume the following latencies for the FP functional units:

- add: 2 clock cycles
- multiply: 10 clock cycles
- divide: 40 clock cycles.

The following slides report the content of the data structures when the `fmul.d` instruction is ready to be committed.

---

# Situation

- Only the two `fld` instructions have been already committed
- The `fsub.d` and `fadd.d` instructions already completed, but still didn't commit, because they are waiting for the completion of `fmul.d`
- The `fdiv.d` is being executed.

---

# Reorder Buffer

| Entry | Busy | Instruction | | State | Destination | Value |
|:-----:|:----:|-------------|---|-------|:-----------:|-------|
| 1 | No  | `fld`    | `f6,32(x2)` | Commit       | f6 | Mem[32 + Regs[x2]] |
| 2 | No  | `fld`    | `f2,44(x3)` | Commit       | f2 | Mem[44 + Regs[x3]] |
| 3 | Yes | `fmul.d` | `f0,f2,f4`  | Write result | f0 | #2 × Regs[f4] |
| 4 | Yes | `fsub.d` | `f8,f2,f6`  | Write result | f8 | #2 − #1 |
| 5 | Yes | `fdiv.d` | `f0,f0,f6`  | Execute      | f0 | |
| 6 | Yes | `fadd.d` | `f6,f8,f2`  | Write result | f6 | #4 + #2 |

---

# Reservation Stations

| Name | Busy | Op | Vj | Vk | Qj | Qk | Dest | A |
|------|:----:|----|----|----|:--:|:--:|:----:|---|
| Load1 | No | | | | | | | |
| Load2 | No | | | | | | | |
| Add1  | No | | | | | | | |
| Add2  | No | | | | | | | |
| Add3  | No | | | | | | | |
| Mult1 | No  | `fmul.d` | Mem[44 + Regs[x3]] | Regs[f4] | | | #3 | |
| Mult2 | Yes | `fdiv.d` | | Mem[32 + Regs[x2]] | #3 | | #5 | |

---

# FP Register Status

| Field | f0 | f1 | f2 | f3 | f4 | f5 | f6 | f7 | f8 | f10 |
|-------|:--:|:--:|:--:|:--:|:--:|:--:|:--:|:--:|:--:|:---:|
| Reorder # | 3 | | | | | | 6 | | 4 | 5 |
| Busy | Yes | No | No | No | No | No | Yes | … | Yes | Yes |

---

# Store instructions

The effective address is computed during the execution stage.

They write to memory when they commit, only.

Therefore, their input operand is required when they commit, rather than in the Write Result stage.

This means that the ROB should have a further field, specifying where the input operand for each store instruction should come from.

---

# Exception Handling

Exceptions are not executed as soon as they are raised, but they are stored in the reorder buffer.

When the instruction is committed, the possible exception is executed, and the following instructions are flushed from the buffer.

If the instruction is flushed from the buffer, the exception is ignored.

**Fully precise exception handling** is thus supported.

---

# Speculating expensive events

When a time-expensive event (e.g., second-level cache miss, TLB miss) occurs speculatively, some processors wait for its execution until the event is no more speculative.

On the other side, low-cost events (e.g., first-level cache miss) are normally executed speculatively.
