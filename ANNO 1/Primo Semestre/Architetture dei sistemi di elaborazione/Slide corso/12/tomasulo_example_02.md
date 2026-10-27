---
marp: true
theme: default
paginate: true
footer: "Slides modified from Prof. D. Patterson, Prof. J. Kubiatowicz, Prof. N. Warter-Perez (Berkeley) and Z. Guz (Technion)"
style: |
  section {
    font-size: 24px;
  }
  section.title {
    text-align: center;
    justify-content: center;
  }
  section.title h1 {
    font-size: 48px;
  }
  table {
    font-size: 19px;
    margin: 0 auto;
  }
  code {
    font-size: 0.9em;
  }
  footer {
    font-size: 11px;
  }
---

<!-- _class: title -->
<!-- _paginate: false -->

# Example of code execution on a processor based on the Tomasulo architecture

Slides modified from Prof. Dave Patterson, Prof. John Kubiatowicz, Prof. Nancy Warter-Perez (Berkeley Un.), and Zvika Guz (Technion)

---

# Tomasulo With Reorder buffer: architecture

<!-- Figure in the original slide: block diagram. -->

*Block diagram (figure in the original slides) — main components:*

- **FP Op Queue** → **Reservation Stations** → **FP adders** / **FP multipliers**
- **From memory** (load data) / **To memory** (stores)
- **Reorder Buffer**: entries ROB1 (oldest) … ROB7 (newest), each with fields *Dest*, *Value*, *Instruction*, *Done?*
- **Registers**: F0, F2, F4, F10
- **RAT** (Register Alias Table): one entry per register (F0, F2, F4, F10)

---

# Tomasulo With Reorder buffer: architecture

Same block diagram as the previous slide, with the RAT highlighted.

> The **Register Alias Table (RAT)** is responsible for mapping between architectural and physical registers, thus implementing **register renaming**.

---

# Code example

```
1. LD   F0, 10(R2)
2. ADDD F10, F4, F0
3. DIVD F2, F10, F6
4. BNE  F2, <LAB01>
5. LD   F4, 0(R3)
6. ADDD F0, F4, F6
7. ADDD F0, F4, F6
<LAB01>
```

---

# Tomasulo With Reorder buffer

Initial state: ROB1 … ROB7 empty, RAT empty, reservation stations empty.

Registers: F0, F2, F4, F10

*Legend for the following slides: Done? **N** = not completed, **Y** = result available, **C** = committed.*

---

# Tomasulo With Reorder buffer: 1

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0 | | LD F0,10(R2) | N |

**Load buffer:** 1 → `10+R2`

**RAT:** F0 → ROB1

---

# Tomasulo With Reorder buffer: 2

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | | LD F0,10(R2) | N |
| ROB2 | F10 | | ADDD F10,F4,F0 | N |

**Load buffer:** 1 → `10+R2`
**Reservation stations:** 2 → `ADDD R(F4), ROB1`

**RAT:** F0 → ROB1, F10 → ROB2

---

# Tomasulo With Reorder buffer: 3

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | | LD F0,10(R2) | N |
| ROB2 | F10 | | ADDD F10,F4,F0 | N |
| ROB3 | F2  | | DIVD F2,F10,F6 | N |

**Load buffer:** 1 → `10+R2`
**Reservation stations:** 2 → `ADDD R(F4), ROB1` · 3 → `DIVD ROB2, R(F6)`

**RAT:** F0 → ROB1, F2 → ROB3, F10 → ROB2

---

# Tomasulo With Reorder buffer: 4, 5, 6

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | | LD F0,10(R2) | N |
| ROB2 | F10 | | ADDD F10,F4,F0 | N |
| ROB3 | F2  | | DIVD F2,F10,F6 | N |
| ROB4 | --  | | BNE F2,<…> | N |
| ROB5 | F4  | | LD F4,0(R3) | N |
| ROB6 | F0  | | ADDD F0,F4,F6 | N |

**Load buffer:** 1 → `10+R2` · 5 → `0+R3`
**Reservation stations:** 2 → `ADDD R(F4), ROB1` · 3 → `DIVD ROB2, R(F6)` · 6 → `ADDD ROB5, R(F6)`

**RAT:** F0 → ROB6, F2 → ROB3, F4 → ROB5, F10 → ROB2

---

# Tomasulo With Reorder buffer: 7

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | | LD F0,10(R2) | N |
| ROB2 | F10 | | ADDD F10,F4,F0 | N |
| ROB3 | F2  | | DIVD F2,F10,F6 | N |
| ROB4 | --  | | BNE F2,<…> | N |
| ROB5 | F4  | | LD F4,0(R3) | N |
| ROB6 | F0  | | ADDD F0,F4,F6 | N |
| ROB7 | F0  | | ADDD F0,F4,F6 | N |

**Load buffer:** 1 → `10+R2` · 5 → `0+R3`
**Reservation stations:** 2 → `ADDD R(F4), ROB1` · 3 → `DIVD ROB2, R(F6)` · 6 → `ADDD ROB5, R(F6)` · 7 → `ADDD ROB5, R(F6)`

**RAT:** F0 → ROB7, F2 → ROB3, F4 → ROB5, F10 → ROB2

---

# Tomasulo With Reorder buffer: 8

The load `LD F4,0(R3)` (ROB5) completes.

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | | LD F0,10(R2) | N |
| ROB2 | F10 | | ADDD F10,F4,F0 | N |
| ROB3 | F2  | | DIVD F2,F10,F6 | N |
| ROB4 | --  | | BNE F2,<…> | N |
| ROB5 | F4  | M[10] | LD F4,0(R3) | **Y** |
| ROB6 | F0  | | ADDD F0,F4,F6 | N |
| ROB7 | F0  | | ADDD F0,F4,F6 | N |

**Load buffer:** 1 → `10+R2`
**Reservation stations:** 2 → `ADDD R(F4), ROB1` · 3 → `DIVD ROB2, R(F6)` · 6 → `ADDD M[10], R(F6)` · 7 → `ADDD M[10], R(F6)`

**RAT:** F0 → ROB7, F2 → ROB3, F4 → ROB5, F10 → ROB2

---

# Tomasulo With Reorder buffer: 9

The two `ADDD F0,F4,F6` (ROB6, ROB7) complete, out of order with respect to the older instructions.

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | | LD F0,10(R2) | N |
| ROB2 | F10 | | ADDD F10,F4,F0 | N |
| ROB3 | F2  | | DIVD F2,F10,F6 | N |
| ROB4 | --  | | BNE F2,<…> | N |
| ROB5 | F4  | M[10] | LD F4,0(R3) | Y |
| ROB6 | F0  | &lt;val2&gt; | ADDD F0,F4,F6 | **Y** |
| ROB7 | F0  | &lt;val3&gt; | ADDD F0,F4,F6 | **Y** |

**Load buffer:** 1 → `10+R2`
**Reservation stations:** 2 → `ADDD R(F4), ROB1` · 3 → `DIVD ROB2, R(F6)`

**RAT:** F0 → ROB7, F2 → ROB3, F4 → ROB5, F10 → ROB2

---

# Tomasulo With Reorder buffer: 10

The load `LD F0,10(R2)` (ROB1) completes.

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | M[2] | LD F0,10(R2) | **Y** |
| ROB2 | F10 | | ADDD F10,F4,F0 | N |
| ROB3 | F2  | | DIVD F2,F10,F6 | N |
| ROB4 | --  | | BNE F2,<…> | N |
| ROB5 | F4  | M[10] | LD F4,0(R3) | Y |
| ROB6 | F0  | &lt;val2&gt; | ADDD F0,F4,F6 | Y |
| ROB7 | F0  | &lt;val3&gt; | ADDD F0,F4,F6 | Y |

**Reservation stations:** 2 → `ADDD R(F4), M[2]` · 3 → `DIVD ROB2, R(F6)`

**RAT:** F0 → ROB7, F2 → ROB3, F4 → ROB5, F10 → ROB2

---

# Tomasulo With Reorder buffer: 11

ROB1 **commits**; the `ADDD F10,F4,F0` result is available and forwarded to the `DIVD`.

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | M[2] | LD F0,10(R2) | **C** |
| ROB2 | F10 | &lt;val4&gt; | ADDD F10,F4,F0 | **Y** |
| ROB3 | F2  | | DIVD F2,F10,F6 | N |
| ROB4 | --  | | BNE F2,<…> | N |
| ROB5 | F4  | M[10] | LD F4,0(R3) | Y |
| ROB6 | F0  | &lt;val2&gt; | ADDD F0,F4,F6 | Y |
| ROB7 | F0  | &lt;val3&gt; | ADDD F0,F4,F6 | Y |

**Reservation stations:** 3 → `DIVD <val4>, R(F6)`

**Registers:** F0 = M[2]
**RAT:** F0 → ROB7, F2 → ROB3, F4 → ROB5, F10 → ROB2

---

# Tomasulo With Reorder buffer: 12

ROB2 **commits**; the `DIVD` result is available.

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | M[2] | LD F0,10(R2) | C |
| ROB2 | F10 | &lt;val4&gt; | ADDD F10,F4,F0 | **C** |
| ROB3 | F2  | &lt;val5&gt; | DIVD F2,F10,F6 | **Y** |
| ROB4 | --  | | BNE F2,<…> | N |
| ROB5 | F4  | M[10] | LD F4,0(R3) | Y |
| ROB6 | F0  | &lt;val2&gt; | ADDD F0,F4,F6 | Y |
| ROB7 | F0  | &lt;val3&gt; | ADDD F0,F4,F6 | Y |

**Registers:** F0 = M[2], F10 = &lt;val4&gt;
**RAT:** F0 → ROB7, F2 → ROB3, F4 → ROB5

---

# Tomasulo With Reorder buffer: 13

ROB3 **commits**.

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | M[2] | LD F0,10(R2) | C |
| ROB2 | F10 | &lt;val4&gt; | ADDD F10,F4,F0 | C |
| ROB3 | F2  | &lt;val5&gt; | DIVD F2,F10,F6 | **C** |
| ROB4 | --  | | BNE F2,<…> | N |
| ROB5 | F4  | M[10] | LD F4,0(R3) | Y |
| ROB6 | F0  | &lt;val2&gt; | ADDD F0,F4,F6 | Y |
| ROB7 | F0  | &lt;val3&gt; | ADDD F0,F4,F6 | Y |

**Registers:** F0 = M[2], F2 = &lt;val5&gt;, F10 = &lt;val4&gt;
**RAT:** F0 → ROB7, F4 → ROB5

---

# Tomasulo With Reorder buffer: 14

The branch `BNE F2,<…>` (ROB4) **commits**: the speculation was correct, so the following instructions are kept.

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | M[2] | LD F0,10(R2) | C |
| ROB2 | F10 | &lt;val4&gt; | ADDD F10,F4,F0 | C |
| ROB3 | F2  | &lt;val5&gt; | DIVD F2,F10,F6 | C |
| ROB4 | --  | | BNE F2,<…> | **C** |
| ROB5 | F4  | M[10] | LD F4,0(R3) | Y |
| ROB6 | F0  | &lt;val2&gt; | ADDD F0,F4,F6 | Y |
| ROB7 | F0  | &lt;val3&gt; | ADDD F0,F4,F6 | Y |

**Registers:** F0 = M[2], F2 = &lt;val5&gt;, F10 = &lt;val4&gt;
**RAT:** F0 → ROB7, F4 → ROB5

---

# Tomasulo With Reorder buffer: 15

ROB5 **commits**.

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | M[2] | LD F0,10(R2) | C |
| ROB2 | F10 | &lt;val4&gt; | ADDD F10,F4,F0 | C |
| ROB3 | F2  | &lt;val5&gt; | DIVD F2,F10,F6 | C |
| ROB4 | --  | | BNE F2,<…> | C |
| ROB5 | F4  | M[10] | LD F4,0(R3) | **C** |
| ROB6 | F0  | &lt;val2&gt; | ADDD F0,F4,F6 | Y |
| ROB7 | F0  | &lt;val3&gt; | ADDD F0,F4,F6 | Y |

**Registers:** F0 = M[2], F2 = &lt;val5&gt;, F4 = M[10], F10 = &lt;val4&gt;
**RAT:** F0 → ROB7

---

# Tomasulo With Reorder buffer: 16

ROB6 **commits**: F0 is updated with &lt;val2&gt;.

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | M[2] | LD F0,10(R2) | C |
| ROB2 | F10 | &lt;val4&gt; | ADDD F10,F4,F0 | C |
| ROB3 | F2  | &lt;val5&gt; | DIVD F2,F10,F6 | C |
| ROB4 | --  | | BNE F2,<…> | C |
| ROB5 | F4  | M[10] | LD F4,0(R3) | C |
| ROB6 | F0  | &lt;val2&gt; | ADDD F0,F4,F6 | **C** |
| ROB7 | F0  | &lt;val3&gt; | ADDD F0,F4,F6 | Y |

**Registers:** F0 = &lt;val2&gt;, F2 = &lt;val5&gt;, F4 = M[10], F10 = &lt;val4&gt;
**RAT:** F0 → ROB7

---

# Tomasulo With Reorder buffer: 17

ROB7 **commits**: F0 is finally updated with &lt;val3&gt;; the RAT is empty.

| ROB | Dest | Value | Instruction | Done? |
|:---:|:----:|:-----:|-------------|:-----:|
| ROB1 | F0  | M[2] | LD F0,10(R2) | C |
| ROB2 | F10 | &lt;val4&gt; | ADDD F10,F4,F0 | C |
| ROB3 | F2  | &lt;val5&gt; | DIVD F2,F10,F6 | C |
| ROB4 | --  | | BNE F2,<…> | C |
| ROB5 | F4  | M[10] | LD F4,0(R3) | C |
| ROB6 | F0  | &lt;val2&gt; | ADDD F0,F4,F6 | C |
| ROB7 | F0  | &lt;val3&gt; | ADDD F0,F4,F6 | **C** |

**Registers:** F0 = &lt;val3&gt;, F2 = &lt;val5&gt;, F4 = M[10], F10 = &lt;val4&gt;
**RAT:** empty
