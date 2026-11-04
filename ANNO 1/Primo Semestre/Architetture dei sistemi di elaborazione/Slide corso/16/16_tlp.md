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
  .small table { font-size: 15px; }
  .note { font-size: 20px; color: #555; }
---

<!-- _class: lead -->
<!-- _paginate: false -->

# Thread Level Parallelism

Politecnico di Torino
Dipartimento di Automatica e Informatica

E. Sanchez

---

# Introduction

It is unlikely that further evolutions in processor or compiler architecture could achieve significant improvements in the exploitation of the available ILP.

On the other side, in many applications there is a significant amount of parallelism available at a higher level (Thread-Level Parallelism, or TLP).

---

# Threads

A thread is a separate process with its own instructions and data.

A thread may correspond to

- a process within a parallel program consisting of multiple processes, or
- an independent process.

---

# Exploiting TLP

There are applications that naturally expose a high degree of TLP (e.g., many server applications, OSs with multiple applications in parallel).

In other cases, the software is written in such a way as to explicitly express the parallelism (e.g., some embedded applications).

In some existing applications it can be relatively difficult to identify and exploit TLP.

---

# Multithreading

In principle, ILP and TLP can be combined:

- an ILP-oriented processor could use TLP as a source of independent instructions to feed the available functional units as much as possible.

Multithreading allows multiple threads to share the functional units of a single processor in an overlapping fashion, duplicating only the threads' private state.

---

# Multithreading (II)

It requires:

- independently storing the state of each thread (register file, PC, page table, etc.)
- independent access to memory (e.g., through the virtual memory mechanism)
- an effective mechanism for switching from one thread to another.

---

# Multithreading types

- **Fine-grained multithreading**: the switch from one thread to another happens at every clock cycle
- **Coarse-grained multithreading**: the switch happens only when an expensive stall arises
- **Simultaneous multithreading (SMT)**: it mixes fine-grained multithreading and superscalar ideas.

---

# Fine-grained multithreading

The execution of multiple threads is interleaved (e.g., in a round-robin fashion, skipping any thread which is stalled at a given time).

The CPU must be able to efficiently switch between tasks at any clock cycle.

- **Advantage:** when an instruction is stalled, other instructions can be found in other threads, avoiding any performance loss.
- **Disadvantage:** individual threads could be slowed down by the concurrent execution of other threads.

---

# Coarse-grained multithreading

The switch to a new thread is performed only on costly stalls.

- **Advantage:** thread switch can be less efficient.
- **Disadvantage:** performance losses from short stalls cannot be avoided.

---

# Simultaneous Multithreading (SMT)

It is a type of fine-grained multithreading enabling a superscalar processor to exploit ILP and multithreading at the same time.

Multiple instructions from independent threads can be issued using dynamic scheduling capabilities to resolve dependencies among them.

Instructions from multiple threads can be mixed in the data path thanks to

- the high number of available registers
- the renaming mechanism.

---

# SMT behavior

Issue slots (4 per cycle, horizontal) over time (10 cycles, vertical) for four processor types:

| Superscalar | Coarse MT | Fine MT | SMT |
|---|---|---|---|
| One thread only; many empty slots, and entire empty cycles after a stall | Whole cycles are filled with one thread; switch to another thread only after a long stall | One thread per cycle, switching every cycle; empty slots remain within a cycle | Slots within the same cycle are filled by instructions from different threads; fewest empty slots |

<p class="note">(Original slide: slot-occupancy diagram; colors/shades identify the threads, white boxes are unused slots.)</p>

---

# SMT implementation

SMT can be implemented on top of an out-of-order processor by

- adding a per-thread renaming table
- keeping separate PCs
- allowing instructions from multiple threads to commit (which requires a separate ROB for every thread).

---

<!-- _class: small -->

# SMT performance wrt single-thread (ST)

Speedup of SMT over ST (values read approximately from the bar chart; dotted line = 1.0):

| Floating point | Speedup | Floating point | Speedup | Integer | Speedup | Integer | Speedup |
|---|---|---|---|---|---|---|---|
| wupwise | ≈1.19 | lucas | ≈1.07 | gzip | ≈1.42 | perlbmk | ≈1.25 |
| swim | ≈1.10 | fma3d | ≈1.19 | vpr | ≈1.24 | gap | ≈1.26 |
| mgrid | ≈0.98 | sixtrack | ≈1.40 | gcc | ≈1.21 | vortex | ≈1.11 |
| applu | ≈0.97 | apptu | ≈1.27 | mcf | ≈1.12 | bzip2 | ≈1.37 |
| mesa | ≈1.33 | facerec | ≈1.33 | crafty | ≈1.16 | twolf | ≈1.12 |
| galgel | ≈1.05 | ammp | ≈1.27 | parser | ≈1.28 | | |
| art | ≈1.30 | equake | ≈0.93 | eon | ≈1.26 | | |

---

# SMT performance wrt single-thread (ST)

**Conclusions:**

- The advantages of SMT wrt ST are higher for integer than for floating point programs.
- SMT advantages vary more widely for floating point programs.

---

# Examples

| Processor | Microarchitecture | Fetch/issue/execute | Func. units | Clock rate (GHz) | Transistors and die size | Power |
|---|---|---|---|---|---|---|
| Intel Pentium 4 Extreme | Speculative dynamically scheduled; deeply pipelined; SMT | 3/3/4 | 7 int., 1 FP | 3.8 | 125M, 122 mm² | 115 W |
| AMD Athlon 64 FX-57 | Speculative dynamically scheduled | 3/3/4 | 6 int., 3 FP | 2.8 | 114M, 115 mm² | 104 W |
| IBM Power5 (1 processor) | Speculative dynamically scheduled; SMT; two CPU cores/chip | 8/4/8 | 6 int., 2 FP | 1.9 | 200M, 300 mm² (estimated) | 80 W (estimated) |
| Intel Itanium 2 | EPIC style; primarily statically scheduled | 6/5/11 | 9 int., 2 FP | 1.6 | 592M, 423 mm² | 130 W |

---

# Industry trend

The current trend is not towards embedding SMT in aggressive speculative processors.

Rather, designers are opting to implement multiple CPU cores on a single die with less aggressive support for multiple issue and multithreading.

---

# Sun T1

It was introduced by Sun in 2005 as a server processor.

It focuses on exploiting TLP more than ILP; throughput is achieved through

- multithreading
- multiple cores.

Each T1 processor contains 8 processor cores, each supporting 4 threads.

---

# T1 processor core

T1 uses fine-grained multithreading, switching to a new thread on each clock cycle.

Each T1 core implements a 6-stage RISC pipeline (the usual 5 stages, plus one for thread switching).

Threads that are waiting due to a pipeline delay or cache miss are bypassed in the scheduling.

The processor is idle only when all four threads are idle or stalled.

Load and branch instructions incur a 3-cycle delay that can possibly be hidden by other threads.

A single set of FP units is shared by the eight cores.

---

# T1 architecture

```
 Core ─┐
 Core ─┤                        ┌─ L2 cache bank + Directory ── To memory
 Core ─┤                        │
 Core ─┼──  Crossbar switch  ───┼─ L2 cache bank + Directory ── To memory
 Core ─┤          │             │
 Core ─┤          │             ├─ L2 cache bank + Directory ── To memory
 Core ─┤       FPU unit         │
 Core ─┘                        └─ L2 cache bank + Directory ── To memory
```

8 cores and a shared FPU unit connect through a crossbar switch to 4 L2 cache banks (each with its directory), each bank linked to memory.
