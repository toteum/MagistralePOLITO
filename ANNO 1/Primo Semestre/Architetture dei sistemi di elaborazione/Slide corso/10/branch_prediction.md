---
marp: true
theme: default
paginate: true
footer: "E. Sanchez – Politecnico di Torino · ASE – 2026/27"
style: |
  section { font-size: 26px; }
  section h1 { font-size: 40px; }
  table { font-size: 20px; }
  .small { font-size: 20px; }
---

<!-- _class: lead -->
<!-- _paginate: false -->

# Branch Prediction Techniques

Politecnico di Torino
Dipartimento di Automatica e Informatica

E. Sanchez

---

# INTRODUCTION

Branches can potentially impact in a very serious way the pipeline performance.

It is possible to reduce the performance losses by predicting how branches will behave.

---

# Branch prediction schemes

They aim at correctly forecasting branches, thus reducing the chance that control dependences cause stalls.

They can be categorized in two groups:

- **static techniques**: they are handled by the compiler resorting to a preliminary analysis of the code
- **dynamic techniques**: they are implemented by the hardware based on the behavior of the code.

---

# Static branch prediction

It can be useful when combined with other static techniques, such as

- Enabling delayed branches
- Rescheduling to avoid data hazards.

---

# Static branch prediction

The compiler may predict branch behavior in different alternative ways:

- Always predicting branches as taken
- Predicting branch behavior depending on branch direction
- Predicting on the basis of profile information coming from earlier runs.

---

# Predicting branches as taken

On the SPEC92 programs this gives:

- 34% average misprediction rate
- highly variable rate (from 9% to 59%).

Other techniques may behave better in the average, but still with very high variations from program to program.

---

# Predicting branch behavior depending on branch direction

This technique is based on the observation that

- Forward branches are more often untaken
- Backward branches are more often taken.

This behavior is mainly due to loop constructs.

---

# Predicting branches based on profile information

This technique is based on

- Identifying a typical sequence of input stimula for the program
- Running the program a limited number of times using these stimula
- Gathering statistics on the behavior of branches
- Using these statistics as predictions.

---

# Profile-based prediction effectiveness

| Integer | Mispred. | Floating point | Mispred. |
|---|---|---|---|
| compress | 12% | doduc | 5% |
| eqntott | 22% | ear | 6% |
| espresso | 18% | hydro2d | 9% |
| gcc | 11% | mdljdp | 10% |
| li | 12% | su2cor | 15% |

---

# Profile-based prediction effectiveness

- **Integer programs:** misprediction rate **15%** average.
- **FP programs:** misprediction rate **9%** average.

---

# Dynamic branch prediction

Dynamic schemas are based on hardware, and use the branch instruction address to activate the different prediction mechanisms.

Dynamic branch prediction can be based on different techniques:

- Branch history table
- One- and two-bit prediction schemes
- Two-level prediction schemes (correlating predictors)
- Branch-target buffer
- Others.

---

# BRANCH HISTORY TABLE

It is the simplest method for dynamic branch prediction.

The Branch History Table (BHT) is a small memory:

- indexed by the lower portion of the address of the branch instruction
- containing for each entry one or more bits recording whether the branch has been taken or not the last time it has been executed.

---

# Algorithm

Each time a branch is decoded

- An access is made in the BHT using the lowest portion of its address as an index
- The prediction stored in the table is used, and the new PC is computed according to the prediction.

When the branch result is known, the BHT is possibly updated.

A BHT using only one bit at every table location is called a **BIMODAL** predictor.

---

# BHT implementation

*(Block diagram)* The instruction address supplies an index (`Ind`, log₂(N) bits) to a log₂(N)-to-N decoding logic that selects one of N words (word 0 … word N-1). Each word holds one bit (T / nT). An N-to-1 mux logic outputs the prediction (Taken / Not Taken). The BHT control logic updates the entry.

---

# Effectiveness

The effectiveness of the method depends on:

- the chance that the BHT entry relates to the branch of interest
- the accuracy of the prediction.

In the RISC-V processor, the evaluation of the branch condition is performed while branch instructions are identified. Therefore, the described technique does not give any advantage.

---

# Example

Consider a loop branch which is taken nine times in a row, then not taken once. Assume that the entry for the branch is not shared with other branches.

The steady-state prediction behavior using a 1-bit BHT will mispredict on the first and last loop iterations.

The prediction accuracy is thus 80%, lower than simply assuming that the branch is taken (90%).

---

# Two-bit Prediction Schemes

They provide higher prediction capabilities.

For every branch, two bits are maintained, and the prediction is changed only after missing twice.

| State | Prediction | On Taken | On Not taken |
|---|---|---|---|
| 11 | Predict taken | 11 | 10 |
| 10 | Predict taken | 11 | 00 |
| 01 | Predict not taken | 11 | 00 |
| 00 | Predict not taken | 01 | 00 |

---

# n-bit Prediction Scheme

It is the general case of the previous one.

It is based on an n-bit saturating counter associated to every branch instruction.

The counter is incremented each time the branch is taken, decremented each time it is not.

When the counter value is greater than one half of its maximum value, the branch is predicted as taken, when it is lower it is predicted as not taken.

Experiments have shown that there is little advantage in using n>2.

This technique is also called **bimodal** branch prediction.

---

# 2-bit saturating counter

States: `00` ⇄ `01` ⇄ `10` ⇄ `11`

- **Taken**: move one state to the right (saturates at `11`)
- **Not Taken**: move one state to the left (saturates at `00`)

---

# Performance impact of branches

It depends on

- prediction accuracy
- branch cost (penalty for misprediction)
- branch frequency (lower for FP programs).

---

# Prediction Accuracy for SPEC89

Assumption: 4096-entry, two-bit prediction buffer.

| Benchmark | Misprediction |
|---|---|
| nasa7 | 1% |
| matrix300 | 0% |
| tomcatv | 1% |
| doduc | 5% |
| spice | 9% |
| fpppp | 9% |
| gcc | 12% |
| espresso | 5% |
| eqntott | 18% |
| li | 10% |

---

# Dependence on Buffer Size

| Benchmark | 4096 entries, 2 bits | Unlimited entries, 2 bits |
|---|---|---|
| nasa7 | 1% | 0% |
| matrix300 | 0% | 0% |
| tomcatv | 1% | 0% |
| doduc | 5% | 5% |
| spice | 9% | 9% |
| fpppp | 9% | 9% |
| gcc | 12% | 11% |
| espresso | 5% | 5% |
| eqntott | 18% | 18% |
| li | 10% | 10% |

---

# CORRELATING PREDICTORS

This approach (also called two-level predictor, or g-select) is based on the dependencies between the results of last branches.

**Example**

```c
if (aa==2)
    aa = 0;
if (bb==2)
    bb = 0;
if (aa !== bb)
{ }
```

The behavior of the last branch is strongly dependent on the result of the previous ones.

---

# (m,n) predictors

They use the behavior of the last m branches to choose from 2^m branch predictors, each of which is a n-bit predictor.

The hardware required for implementing this scheme is very simple:

- The history of the most recent m branches is recorded in an m-bit shift register, where each bit records whether the branch was taken or not.
- The branch-prediction buffer is indexed using a concatenation of the low-order bits from the branch address with the m low-order history bits.

---

# (1,1) predictor

In this case: m = 1, n = 1.

Each branch is associated with 2^m (two) predictors of n (one) bits:

- one reporting the prediction in the case the previous branch was taken
- one with the prediction in the case the previous branch was not taken.

**Warning:** the two branches the prediction is based on can be different.

---

# (2,2) predictor implementation

*(Block diagram)* 4 bits of the branch address select one of 16 entries; the 2-bit global branch history (a 2-bit shift register) selects one of 4 columns of 2-bit-per-branch predictors. The selected 2-bit predictor (XX) gives the prediction.

---

# Performance comparison

| Benchmark | 4096 entries, 2 bits | Unlimited, 2 bits | 1024 entries (2,2) |
|---|---|---|---|
| nasa7 | 1% | 0% | 1% |
| matrix300 | 0% | 0% | 0% |
| tomcatv | 1% | 0% | 1% |
| doduc | 5% | 5% | 5% |
| spice | 9% | 9% | 5% |
| fpppp | 9% | 9% | 5% |
| gcc | 12% | 11% | 11% |
| espresso | 5% | 5% | 4% |
| eqntott | 18% | 18% | 6% |
| li | 10% | 10% | 5% |

---

# Experimental Evidence

Prediction accuracy does not grow significantly by increasing

- the buffer size
- the number of bits per predictor.

---

# BRANCH-TARGET BUFFER

Reducing the negative effects of control dependencies requires knowing as soon as possible

- whether the branch has to be taken or not
- the new value of the PC (if the branch is assumed to be taken).

The later issue is faced by introducing a branch-target buffer (or cache).

Each entry of the branch-target buffer contains

- the address of the considered branch
- the target value to be loaded in the PC.

Using the branch-target buffer, the PC is loaded with the new value at the end of the IF stage, i.e., even before the branch instruction is decoded.

---

# Branch-target Buffer: Architecture

*(Diagram)* The PC of the instruction to fetch is looked up in the buffer. Each entry has an **Address** field, a **Target** (predicted PC) field and a bit "branch predicted taken or untaken".

- **No** match: instruction is not predicted to be branch. Proceed normally.
- **Yes** match: instruction is branch and predicted PC should be used as the next PC.

Note: the "taken/untaken" field is **not strictly necessary**.

---

# Branch-target Buffer: Behavior

**IF:** send PC to memory and branch-target buffer. Entry found?

- **No** → (ID) is instruction a taken branch?
  - No: normal instruction execution
  - Yes: (EX) enter branch instruction address and next PC into branch-target buffer
- **Yes** → (ID) send out predicted PC. Taken branch?
  - No: (EX) mispredicted branch, kill fetched instruction; restart fetch at other target; delete entry from target buffer
  - Yes: (EX) branch correctly predicted; continue execution with no stalls

---

# Branch-target buffer: Advanced Issues

If a two-bit prediction strategy is adopted, it is possible to combine a branch-target buffer with a branch prediction buffer (i.e., branch history table).

---

# Branch-target buffer: Performance Effects

Let assume the following penalty parameters

| Instruction in buffer | Prediction | Actual branch | Penalty c.c. |
|---|---|---|---|
| Yes | taken | taken | 0 |
| Yes | taken | not taken | 2 |
| No | | taken | 2 |
| No | | not taken | 0 |

Let also assume that

- the prediction accuracy is 90%
- the hit rate in the buffer is 90%
- taken branches are 60%.

Which is the total branch penalty?

---

# Solution

Branch Penalty = Hit branches & Not Taken + Miss branches & Taken

= (percent buffer hit rate × percent incorrect predictions × 2) + ((1 − percent buffer hit rate) × taken branches × 2)

= (90% × 10% × 2) + (10% × 60% × 2)

= 0.18 + 0.12 = **0.30 c.c.**

This figure should be compared with the 0.50 clock cycles per branch penalty existing with delayed branches.

---

# Global predictor with index selection (*gselect*)

A saturated-counter prediction table is accessed by concatenating the branches global history (GR) and the branch address (PC).

*(Diagram)* GR (n bits) and PC (m bits) are concatenated into an (n+m)-bit index into the table of counts, which outputs `predictTaken`. The `Taken` outcome updates both GR and the counters.

---

# Global history with index sharing (*gshare*)

A saturated-counter prediction table is accessed by XORing the branches global history (GR) and the branch address (PC).

*(Diagram)* GR (m bits) and PC (n bits) are XORed to give an n-bit index into the table of counts, which outputs `predictTaken`. The `Taken` outcome updates both GR and the counters.

---

# Performance comparison

*(Chart: conditional branch prediction accuracy vs. predictor size, 32 B – 64 KB)*

- gshare-best and gselect-best behave very similarly, from ~91% (64 B) to ~97% (64 KB)
- plain global predictor stays lower, from ~89% (64 B) to ~96% (64 KB)

---

# Performance comparison

*(Chart: conditional branch prediction accuracy (%) per benchmark — bimodal, gshare, bimodal/gshare)*

Benchmarks: doduc, eqntott, espresso, fpppp, gcc, li, mat300, nasa7, spice, tomcatv, average.

The combined bimodal/gshare predictor gives the best average accuracy (≈ 95–96%), above gshare (≈ 94%) and bimodal (≈ 91–92%).

---

# Tournament predictor

- **Global predictor:** uses the history bits to index the predictors.
- **Local predictor:** uses the address of the branch to index the predictors.

The tournament predictor combines *global* and *local* predictors, selected through a 2-bit saturated counter per branch to choose among the most effective of the two predictors.

*(Diagram)* Branch history → global predictors; branch address → selector and local predictors; the selector drives a mux that outputs the prediction.

---

# Performance comparison

*(Chart: conditional branch misprediction rate vs. total predictor size, 0 – 512 kB)*

| Predictor | Asymptotic misprediction rate |
|---|---|
| Local 2-bit predictors | ≈ 6.8% |
| Correlating predictors | ≈ 3.7% |
| Tournament predictors | ≈ 2.6% |
