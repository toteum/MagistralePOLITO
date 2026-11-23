---
marp: true
theme: default
paginate: true
size: 4:3
footer: "Paolo BERNARDI"
style: |
  section { font-size: 26px; }
  section.lead { text-align: center; justify-content: center; }
  h1 { color: #1f3a5f; }
  table { font-size: 18px; }
---

<!-- _class: lead -->
<!-- _paginate: false -->

# Applications & Tools
# ARM
## Advanced RISC Machines

Paolo BERNARDI

---

# Introduction

- The ARM processor was first developed (between 1983 and 1985) by Acorn Computers, Ltd., based in Cambridge (UK).
- ARM designers were heavily influenced by Berkeley RISC I.
- In 1990, ARM Ltd. was founded by Acorn, Apple and VLSI.
- Several versions of ARM processors were designed in the following years.
- Today, ARM cores are widely popular among SoC designers, mainly because they show a very good tradeoff between performance and power consumption.
- ARM does not manufacture silicon
- More information about ARM on the web site: http://www.arm.com/aboutarm/

---

# A few iconic products based on Arm Architecture

Some of them with processors developed by local Arm team

- Nokia 3310 (2000)
  - ARM7TDMI (150-250MHz)
- Playstation Vita (2011)
  - Cortex-A9 MP Core
- Galaxy watch 4 (2018)
  - Cortex-A55 (1.18Ghz) – GPU Mali G68
- Samsung Galaxy S22 (2022)
  - Cortex-X2 (3GHz) + Cortex-A710 + Cortex-A510
- Graviton3 (2020)
  - Neoverse-V1

<!-- Slide originale con immagini di prodotti (chip in mano, smartwatch, PS Vita). -->

---

# ARM Offices Worldwide

- **United Kingdom**: Cambridge, Blackburn, Maidenhead, Sheffield
- **Norway**: Trondheim — **Sweden**: Lund
- **Germany**: Munich — **Slovenia**: Sentjernej
- **France**: Paris, Grenoble, Sophia Antipolis
- **Israel**: Kfar Saba
- **USA** — Washington: Olympia, Seattle; Michigan: Detroit; Massachusetts: Boston; California: Irvine, San Jose, San Diego; Texas: Austin, Plano
- **China**: Beijing, Shanghai, Shenzhen — **Korea**: Seoul
- **Japan**: Yokohama — **Taiwan**: Taipei
- **India**: Bangalore — **Singapore**: Toa Payoh

<!-- Slide originale: mappa mondiale con gli uffici. -->

---

# ARM processors

- They are mainly sold as cores, to be used for integration in Systems on Chip (SoCs).
- Cores can be
  - **Hard cores**: ARM provides a physical layout implemented in a given technology
  - **Soft cores**: ARM provides a high-level description that can be then synthesized to any technology by the designer.
- In a few cases, ARM processors have been delivered as stand-alone devices.

---

# ARM is everywhere

| | |
|---|---|
| **70%** of the world's population uses Arm technology | **20+ bn** Arm-based cellular modems shipped to-date |
| **100x** compute increase since 2009 | **95%** of the world's smartphones are based on Arm |
| **55%** of consumer devices are powered by Arm IP | **280+ bn** Arm-based chips shipped to date |
| **90%** of wearables powered by Arm-based SoCs | **50%** of automotive MCUs are powered by Arm-based SoCs |

<!-- Le coppie numero/descrizione provengono da un layout grafico: l'abbinamento è stato ricostruito dal testo OCR. -->

---

# ARM processor families

**Cortex A**
- Application-Class CPU
  - Smartphones
  - Datacenters/Cloud/HPC

**Cortex R**
- Real Time Class CPU
  - Brake systems
  - Avionics, Automotive
  - Medical devices

**Cortex M**
- Embedded Energy efficient
  - Embedded in other chips: ASICs
  - Microcontroller
  - IoT

---

# ARM processor families

| Cortex-M | Cortex-R | Cortex-A |
|---|---|---|
| MCU + DSP | RTOS (shared with M) | Rich OS |
| Smallest footprint / lowest power | Highest performance / real-time | Highest performance |

---

# ARM processors

- **Classic ARM Processors**: ARM7, ARM9, ARM11
- **Embedded Cortex Processors**: Cortex-M0, M1, **M3**, M4, Cortex-Rx (R4, R5, R7)
- **Application Cortex Processors**: Cortex-A5, A7, A8, A9, A15

Axes: *Performance, Functionality* (vertical) vs *Capability* (horizontal).
Cortex-M3 is highlighted (case of study).

---

# ARM processors

Example of ARM-based SoCs (NXP S32G family, ISO 26262):

| Series | Product | Cores | Memory | Features | Package | ISO 26262 |
|---|---|---|---|---|---|---|
| S32G2 | S32G274A | 3x Cortex-M7 + 4x Cortex-A53 | 8 MB | CAN FD, FlexRay, LIN, SPI, PCIe, GMAC, LLCE, PFE, HSE-H, XRDC | FBGA525 | Up to ASIL D |
| S32G2 | S32G254A | 3x Cortex-M7 + 2x Cortex-A53 | 8 MB | CAN FD, FlexRay, LIN, SPI, PCIe, GMAC, LLCE, PFE, HSE-H, XRDC | FBGA525 | Up to ASIL D |
| S32G3 | S32G399A | 4x Cortex-M7 + 8x Cortex-A53 | 20 MB | CAN FD, FlexRay, LIN SPI, PCIe, GMAC, LLCE\*, PFE\*, HSE-H\*, XRDC\* | FBGA525 | Up to ASIL D |

S32G2: S32G254A, S32G274A — S32G3: S32G378A, S32G379A, S32G398A, S32G399A (8,500 – 36,300 DMIPS; package pinout and software compatibility).

---

# ARM world

- Partners ecosystem:
  - Silicon Partners
  - Design Support Partners
  - Software, Training and Consortia Partners
- Examples: Infineon, ST, NXP, Intel, Xilinx, Cadence, Synopsys, Mentor, IBM, Windows Embedded, Ubuntu, Red Hat, Green Hills Software, VMware, Keil (Tools by ARM)

<!-- Slide originale: collage di loghi dei partner. -->

---

# ARM world

- ARM architecture embedded in System-on-chip (SoC)
- ARM Operating Systems
- ARM Compile – Support – Debug tools

---

# System-on-Chip (SoC)

- SoCs are entire systems integrated in a single piece of silicon
  - They are composed of modules called **Embedded Cores**.

*Diagram: a usual SoC derivative built from a reuse platform in which over 70% of the design content could come from reuse. Soft cores (standard functions, bus-compatible peripherals), hard cores (technology-specific memory, microprocessor core), legacy core, user-defined core, DSP core, third-party core, CPU core, memory array, Logic BIST / Memory BIST, boundary scan TAP control, I/O pads.*

---

# SoC layout example

Main blocks visible in the layout:

- Processor Core
- Memory banks
- ADC - DAC
- Pin Pad

---

# ARM-based commercial SoCs

- **SAMSUNG**: http://www.samsung.com/global/business/semiconductor/products/mobilesoc/Products_ApplicationProcessor.html
- **NXP**: http://www.standardics.nxp.com/microcontrollers/
  - http://www.nxp.com/documents/data_sheet/LPC1769_68_67_66_65_64_63.pdf (page 6)
- **STMicroelectronics**: http://www.st.com/mcu/
  - http://www.st.com/mcu/contentid-34-86-STR710_EVAL.html
- …and many others…

---

# ARM compliant Operating Systems

- Microsoft Windows CE
- Linux: many releases
  - http://www.debian.org/ports/arm/
  - plenty of kernel to be customized
  - WIKI for problem solving

All of them require a **bootloader** to be launched

Das U-Boot: http://sourceforge.net/projects/u-boot/

---

# Tool chain

C/C++ Code + ASM Code → **CROSS COMPILER** (uses Processor Information, ISA) → **EXECUTABLE Code** → **LOADER**

- EMULATION / SW DEBUG
- HW DEBUG
- JTAG access port — IEEE 1149.1

---

# ARM Tool chain

- CROSS-COMPILATION / EMULATION / SW DEBUG
  - WINDOWS: http://www.keil.com/
  - LINUX: http://www.codesourcery.com/gnu_toolchains/arm
- LOADING TOOLS
  - Ad-hoc tools released with products: http://www.keil.com/
  - Generic and customizable tools
    - OPENWINCE: http://openwince.sourceforge.net/
- HW DEBUG TOOLS
  - Based on internal debug structures such as Embedded ICE (based on IEEE 1500 HW structures)

---

# What do we learn in this part of the course

- ARM assembly principles
  - Instruction Set Architecture
  - C + ASM programming by following ABI standards
- System-on-Chip level programming including
  - Peripheral management
  - Clock and power modes management
  - Internal, SW and HW interrupts management
    - Exceptions due to unexpected execution flaws
    - SW interrupts towards system call understanding
    - HW interruptions
      - Possible sources of hw interrupt including internal modules (i.e., timers) and external events (i.e., button pression)
      - Interrupt controller behavior
- Extended system on-board features.

---

# Case of study

**ARM V7-M Architecture**

- **Landtiger board**
  - Based on a NXP system-on-chip **LPC1768** including a ARM 32-bit Cortex-M3 Microcontroller with a full set of on-chip peripheral cores
  - Mounting several additional devices and connectors on board
- KEIL uVision software
  - Trial version with 32K code limitation
  - Full use of the debugging features
  - Very accurate timing calculation
- HW debug enabled by an additional component called real-view, which implements a ULINK2 jtag based connection.

---

# Case of study

**ARM V7-M Architecture**

- **Landtiger board**
  - Based on a NXP system-on-chip **LPC1768** including a ARM 32-bit Cortex-M3 Microcontroller with a full set of on-chip peripheral cores
  - Mounting several additional devices and connectors on board
- KEIL uVision software
  - Trial version with 32K code limitation
  - Full use of the debugging features
  - Very accurate timing calculation
- HW debug enabled by an additional component called real-view, which implements a ULINK2 jtag based connection.

**Board Emulation system** (Politecnico di Torino – LandTiger Emulator v1.2-0)

---

<!-- _class: lead -->
<!-- _paginate: false -->
<!-- footer: "Computer Architectures - Politecnico di Torino" -->

# ARM v7-M Architecture

Renato Ferrero, Paolo Bernardi,
Matteo Sonza Reorda, Ernesto Sanchez

Politecnico di Torino
Dipartimento di Automatica e Informatica (DAUIN)
Torino - Italy

*This work is licensed under the Creative Commons (CC BY-SA) License. To view a copy of this license, visit http://creativecommons.org/licenses/by-sa/3.0/*

---

# What's Happening in Microcontrollers?

- Microcontrollers are getting **cheap**
  - 32-bit ARM Cortex-M3 Microcontrollers @ $1
  - Some microcontrollers sell for as little as $0.65
- Microcontrollers are getting **powerful**
  - Lots of processing, memory, I/O in one package
  - Floating-point is even available in some!
- Microcontrollers are getting **interactive**
  - Internet connectivity, new sensors and actuators
  - LCD and display controllers are common

---

# ARM generic Architecture

*Block diagram: address register, incrementer, register bank, multiply register, barrel shifter, ALU, data out register, data in register, instruction decode & control; A bus, B bus, ALU bus, PC path; A[31:0], D[31:0], control.*

---

# ARM generic Architecture

*(same diagram)*

The register bank has **two read ports and one write port**.
One additional read port and one additional write port are reserved for r15.

---

# Data processing reg-reg instruction execution

- Instruction i is executed:
  - Two operands are read from registers *Rn* and *Rm*
  - One operand is possibly rotated
  - The ALU generates the result
  - The result is written to register *Rd*
  - A further instruction is fetched from memory
  - The PC is updated

*(a) register - register operations*

---

# Data processing reg-imm instruction execution

- Instruction i is executed:
  - One operand is read from register *Rn*, the other is an immediate
  - One operand is possibly rotated
  - The ALU generates the result
  - The result is written to register *Rd*
  - A further instruction is fetched from memory
  - The PC is updated

*(b) register - immediate operations*

---

# Data transfer instructions

- They require two clock cycles for the Execute stage
- In the first, the address is computed using one register and one immediate

*(a) 1st cycle - compute address*

---

# Data transfer instructions

- In the second clock cycle:
  - The memory is accessed
  - The source register is sent to the memory (STR instruction)

*(b) 2nd cycle - store data & auto-index*

---

# Branch instructions

- These first compute the target address, adding an immediate (shifted by 2 positions) to the PC
- Then, the pipeline is flushed and refilled

*(a) 1st cycle - compute branch target*

---

# Branch and link instructions

- In this case, a further clock cycle is required (while the pipeline is refilled) to save the return address in r14

*(b) 2nd cycle - save return address*

---

<!-- _class: lead -->

# ARM Cortex–M3

Case of study for Computer Architectures

---

# ARM family and architecture

| Architecture | Cores | Instruction set |
|---|---|---|
| v4 | ARM7TDMI, SC100 | ARM 32 bit, Thumb 16 bit |
| v5 | ARM946, ARM968, ARM926 | ARM 32 bit, Thumb 16 bit |
| v6 | ARM1156T2, ARM1136, ARM1176, ARM176JZ, ARM11MP | ARM 32 bit, Thumb 16 bit, Thumb-2 |
| v7 | Cortex-R4, R5, R7, Cortex-A5, A8, A9, A12, A15 | ARM 32 bit, Thumb 16 bit, Thumb-2 |
| v6-M | Cortex-M0, M1, SC000 | Thumb 16 bit |
| **v7-M** | **Cortex-M3**, M4, SC300, M7 | Thumb 16 bit, Thumb-2 |
| v8 | Cortex-A53, A57 | ARM 64 bit, Thumb 16 bit |

Legend: Classic / Embedded / Application. Cortex-M3 is highlighted.

---

# ARM Cortex–M3

*Block diagram:*

- Nested Vectored Interrupt Controller
- Wake Up Interrupt Controller Interface
- CPU
- Code Interface, Memory Protection Unit, SRAM & Peripheral Interface
- Bus Matrix
- Data Watchpoint, Flash Patch & Breakpoint, ITM Trace, ETM Trace
- Debug Access Port, Serial Wire Viewer, Trace Port

---

# Cortex-M3 Datapath

*Block diagram: Instruction Decode, Register Bank (A, B, Writeback), Mul/Div, Barrel Shifter, ALU, Write Data Register, Read Data Register, two Address Incrementers and Address Registers; signals I_HRDATA, D_HWDATA, D_HRDATA, D_HADDR, I_HADDR, INTADDR.*

---

# Cortex-M3 Pipeline

- Cortex-M3 has 3-stage fetch-decode-execute pipeline

| 1st Stage – Fetch | 2nd Stage – Decode | 3rd Stage – Execute |
|---|---|---|
| Fetch (Prefetch) | Instruction Decode & Register Read, AGU, Branch | Address Phase & Write Back, Data Phase Load/Store & Branch, Multiply & Divide, Shift, ALU & Branch → Write |

Branch forwarding & speculation; Execute stage branch (ALU branch & Load Store Branch).

---

# Branch Pipeline

- It takes 3 cycles to complete the branch
- Worst case scenario – indirect branch taken
  - They always flush and refill the pipeline
  - No delayed branch mechanism is supported

| Address | Operation | Pipeline |
|---|---|---|
| 0x8000 | BX r5 | F D E |
| 0x8002 | SUB | F D |
| 0x8004 | ORR | F |
| 0x8FEC | AND | F D E |
| 0x8FEE | ORR | F D E |
| 0x8FF0 | EOR | F D E |

---

# LDR Pipeline

- The read cycle must complete on the bus before the LDR instruction can complete since there is only one write-back port in the register file

| Operation | Pipeline |
|---|---|
| ADD | F D E |
| SUB | F D E |
| LDR | F D Ea Ed |
| AND | F D S E |
| ORR | F S D E |
| EOR | F D E |

---

# ARM Cortex-M3 Processor
## block diagram with debug modules

- NVIC: 1-240 interrupts, 8-256 priorities
- ARM Cortex-M3 Core (I and D buses), MPU
- DAP (JTAG/SWD), FPB (BKPT)
- ETM (instruction trace), ITM (instrumentation trace), DWT (data trace)
- TPIU (trace port): 5-pin Trace Port, 1-pin Serial-Wire Viewer
- Bus Matrix → Code Buses (to Flash, to Code SRAM), System Bus (to Stack SRAM, to Peripherals)

---

# ARM Cortex-M3 Processor – programmer view

- 16+2 32-bit registers
- Efficient interrupt handling
- Power management enabling idle mode
- Efficient debug and development support features
  - Breakpoints - Watchpoints
  - Instruction Trace
- Strong OS support
  - User/Supervisor model
- Designed to be fully programmed in C, C++
  - even reset, interrupts and exceptions

---

# Cortex-M3 Register Set

- 16+2 32-bit wide
- The following data types are supported:
  - byte: 8 bits
  - halfword: 16 bits
  - word: 32 bits

| Register | Role |
|---|---|
| r0 – r12 | general purpose |
| R13 (sp) | used as stack pointer (Sp_proc / Sp_main) |
| R14 (lr) | used as link register |
| R15 (pc) | used as program counter |
| xPSR | program status register |

A replica of the stack pointer register (PSP) is available to ease interrupt management.

---

# PSR - Program Status Register

- It can be accessed all at once or as a combination of 3 registers:
  - Application Program Status Register (APSR)
  - Execution Program Status Register (EPSR)
  - Interrupt Program Status Register (IPSR)

| Bits | 31 … 27 | 26-25 | 24 | … | 19-16 | 15-10 | … | 8-0 |
|---|---|---|---|---|---|---|---|---|
| Field | N Z C V Q | IT/ICI | T | | GE | ICI/IT | | ISRNUM |

---

# Application Program Status Register

- It contains:
  - **N**: Negative result from ALU flag
  - **Z**: Zero result from ALU flag
  - **C**: ALU operation Carried out
  - **V**: ALU operation oVerflowed
  - **GE**: Greater Than or Equal flag
  - "sticky" **Q** flag

---

# EPSR and IPSR

- The Execution Program Status Register contains:
  - **IT**: IF-THEN instruction status bits
  - **ICI**: Interrupt-Continuable Instruction bits
  - **T**: Thumb bit
- The Interrupt Program Status Register contains an exception number used in exception handling.

---

# The T bit

- The mechanism to switch to/from Thumb instructions is driven by the T bit in the CPSR:
  - If T=1, the processor interprets the fetched code as a sequence of Thumb instructions
  - If T=0, the processor interprets the fetched code as a sequence of usual ARM instructions.
- The value of T can be changed via software.

---

# The Thumb Instruction Set

- Some of the ARM processors (those with a T in the acronym) support the Thumb instruction set (together with the standard ARM instruction set)
- In the Thumb instruction set
  - Instructions are encoded on 16 bits
  - Instructions are less powerful
  - Instructions are less.

---

# Thumb-2

- Thumb-2 is a further instruction set, introduced by ARM in 2003
- Thumb-2 is supported by the latest ARM processor cores, which build on the ARM7 architecture
- Thumb-2
  - is a superset of Thumb (thus guaranteeing backward compatibility)
  - includes new 16-bit instructions
  - includes some 32-bit instructions.

---

# Thumb-2 vs. Thumb

- Thumb-2 is faster than Thumb, but still produces a very compact code

*Charts (RVDS 2.2):*
- Code density vs performance: Thumb-2 is **31% smaller** than ARM, with **up to 38% more performance** than Thumb.
- Code size: ARM (100) > Thumb-2 (~72) > Thumb (~68)
- Performance: ARM (100) ≳ Thumb-2 (~96) > Thumb (~76)

---

# Processor operating modes and levels

- Two operating modes:
  - **thread mode**: on reset or after an exception
  - **handler mode**: when an exception occurs
- Two access levels:
  - **user level**: limited access to resources
  - **privileged level**: access to all resources
- Handler mode is always privileged.

---

# AMBA Bus System

- The AMBA specification includes 3 busses:
  - The **Advanced High-Performance Bus (AHB)**:
    - it is used to connect high-performance modules.
    - It supports burst mode data transfers and split transactions.
    - All timing is referenced to a single clock edge.
  - The **Advanced System Bus (ASB)**:
    - it is an old specification, to be substituted by AHB (kind of legacy type of bus you can even find in some systems based on old architectures)
  - The **Advanced Peripheral Bus (APB)**:
    - offers a simpler interface for low-performance peripherals.
    - APB is generally used as a local secondary bus which appears as a slave module on the AHB.

---

# AMBA Bus System

- **AHB** (High Performance, Pipelined, Burst Support, Multiple Bus Masters):
  High Performance ARM processor, High Bandwidth External Memory Interface, High-bandwidth on-chip RAM, DMA Bus Master
- **APB Bridge** → **APB** (Low Power, Non-pipelined, Simple Interface):
  UART, Timer, Keypad, PIO

---

# Clock distribution

- ARM systems like ARM v7-M then need two clocks
  - High frequency for CPU and high-speed system components
  - Low frequency for peripheral cores that requires less performance or must operate at limited speed (i.e., I/O communications)
- The CPU clock (CCLK) and peripheral clock (PCLK) gets clock input from a PLL (Phase Lock Loop), VPB (VLSI Peripheral Bus) Divider, or from external source.
- After RESET, configuration of PLL and VPB Divider would be first thing to do.

*Crystal / oscillator / external clock source (F<sub>OSC</sub>) → PLL0 → Processor clock (CCLK); PLL0 → VPB DIVIDER → APB clock (PCLK)*

---

# Power Management capabilities

- Multiple sleep (idle) modes supported
  - Sleep Now – Wait for Interrupt/Event instructions
  - Sleep On Exit – Sleep immediately on return from last ISR
  - Deep Sleep
    - Long duration sleep, so PLL can be stopped
- Cortex-M3 system is clock gated in all sleep modes
  - Sleep signal is exported allowing external system to be clock gated also
  - NVIC interrupt Interface stays awake
- Wake-Up Interrupt Controller (WIC)
  - External wake-up detector allows Cortex-M3 to be fully powered down
  - Effective with State-Retention / Power Gating (SRPG) methodology

---

# Memory Map organization

- Very simple linear 4GB memory map
- The Bus Matrix partitions memory access via the AHB and PPB buses

| Address range | Region | Size |
|---|---|---|
| 0xE0100000 – 0xFFFFFFFF | System | |
| 0xE0040000 – 0xE00FFFFF | Debug Components | |
| 0xE0000000 – 0xE003FFFF | SCS + NVIC | |
| 0xA0000000 – 0xDFFFFFFF | External Peripheral | 1 GB |
| 0x60000000 – 0x9FFFFFFF | External RAM | 1 GB |
| 0x40000000 – 0x5FFFFFFF | Peripheral | ½ GB |
| 0x20000000 – 0x3FFFFFFF | RAM | ½ GB |
| 0x00000000 – 0x1FFFFFFF | Code Space | ½ GB |

Buses: INTERNAL PPB, SYSTEM AHB, ICODE AHB, DCODE AHB, APB.

---

# NXP LPC176x/5x block diagram and memory map

*Block diagram: ARM Cortex-M3 with test/debug interface and emulation trace module; DMA controller; Ethernet 10/100 MAC; USB device/host/OTG; Flash accelerator, Flash 512 kB; SRAM 32 kB, ROM 8 kB, SRAM 16 kB ×2; HS GPIO; multilayer AHB matrix; AHB to APB bridges.*

- **APB slave group 0**: SSP1, UARTs 0 & 1, CAN 1 & 2, I²C 0 & 1, SPI0, Capture/compare timers 0 & 1, Watchdog timer, PWM1, 12-bit ADC, Pin connect block, GPIO interrupt control, 32 kHz oscillator, Real Time Clock, backup registers
- **APB slave group 1**: SSP0, UARTs 2 & 3, I2S, I²C2, Capture/compare timers 2 & 3, Repetitive interrupt timer, External interrupts, DAC, System control, Motor control PWM, Quadrature encoder

Shaded peripheral blocks support General Purpose DMA.

---

# NXP LPC176x/5x memory map

> Not all 4GB are used, there are some «holes» in the memory — 2³² addresses (addr bus 32 bits)

| Address | Region |
|---|---|
| 0xE010 0000 – 0xFFFF FFFF | reserved |
| 0xE000 0000 | private peripheral bus |
| 0x5000 0000 – 0x5020 0000 | AHB peripherals |
| 0x4200 0000 | peripheral bit band alias addressing |
| 0x4008 0000 – 0x4010 0000 | APB1 peripherals |
| 0x4000 0000 – 0x4008 0000 | APB0 peripherals |
| 0x2200 0000 | AHB SRAM bit band alias addressing |
| 0x2009 C000 – 0x200A 0000 | GPIO |
| 0x2007 C000 – 0x2008 4000 | AHB SRAM (2 blocks of 16 kB) |
| 0x1FFF 0000 – 0x1FFF 2000 | 8 kB boot ROM |
| 0x1000 0000 – 0x1000 8000 | 32 kB local static RAM |
| 0x0000 0000 – 0x0008 0000 | 512 kB on-chip flash |

The **Interrupt Vector Table** (active interrupt vectors, +256 words) sits at 0x0000 0000 – 0x0000 0400.

---

# NXP LPC176x/5x memory map – peripherals

**AHB peripherals** (0x5000 0000): 0 Ethernet controller, 1 GPDMA controller, 2 reserved, 3 USB controller.

**APB0 peripherals** (0x4000 0000): 0 WDT, 1 TIMER0, 2 TIMER1, 3 UART0, 4 UART1, 5 reserved, 6 PWM1, 7 I2C0, 8 SPI, 9 RTC + backup registers, 10 GPIO interrupts, 11 pin connect, 12 SSP1, 13 ADC, 14 CAN AF RAM, 15 CAN AF registers, 16 CAN common, 17 CAN1, 18 CAN2, 19-22 reserved, 23 I2C1, 24-31 reserved.

**APB1 peripherals** (0x4008 0000): 0-1 reserved, 2 SSP0, 3 DAC, 4 Timer 2, 5 Timer 3, 6 UART2, 7 UART3, 8 I2C2, 9 reserved, 10 I2S, 11 reserved, 12 repetitive interrupt timer, 13 reserved, 14 motor control PWM, 15 QEI, 16-30 reserved, 31 system control.

---

# Exception Handling

- Reset
- NMI
- Faults
  - Hard Fault
  - Memory Manage
  - Bus Fault
  - Usage Fault
- SVCall
- Debug Monitor
- PendSV
- SysTick Interrupt
- External Interrupt

> *Interrupt* is a term used in the ARM scenario to identify an exception caused by an external event

---

# Interrupt Handling

- One Non-Maskable Interrupt (INTNMI) supported
- A Nested Vectored Interrupt Controller (NVIC) is tightly coupled with processor core
  - 1-240 prioritizable interrupts supported

*INTNMI and 1-240 interrupts INTISR[239:0] → NVIC → Cortex-M3 Processor Core*

---

# Interrupt Vector table in v7-M architecture

- An "interrupt vector table" (IVT) is a data structure that associates a list of interrupt handlers with a list of interrupt requests in a table of interrupt vectors.
- Each entry manages an exception, interrupt, or other atypical event such as a reset.
- There are 2 possibilities:
  - The table content is composed of branch instructions to the specific handler
  - The table stores the addresses of the handler, which is loaded in the PC as soon as the exception arises.

---

# Interrupt Vector table in v7-M architecture (II)

| Exception Type | Index | Vector Address |
|---|---|---|
| (Top of Stack) | 0 | 0x00000000 |
| Reset | 1 | 0x00000004 |
| NMI | 2 | 0x00000008 |
| Hard fault | 3 | 0x0000000C |
| Memory management fault | 4 | 0x00000010 |
| Bus fault | 5 | 0x00000014 |
| Usage fault | 6 | 0x00000018 |
| SVcall | 11 | 0x0000002C |
| Debug monitor | 12 | 0x00000030 |
| PendSV | 14 | 0x00000038 |
| SysTick | 15 | 0x0000003C |
| Interrupts | ≥16 | ≥0x00000040 |

- Each line contains an address to be copied in the PC in case a specific exception occurs.
- The access mechanism to the table is hardware-based and «transparent» to the programmer.
- Anyway, it is a programmer duty to setup the IVT at boot time.

---

# Features of ARM Instruction Sets

- Instructions are 32 (or 16) bits long.
- Every instruction can be conditionally executed.
- A load/store architecture
  - Data processing instructions act only on registers
  - Three operand format
  - Combined ALU and shifter
  - Memory access instructions with auto-indexing
