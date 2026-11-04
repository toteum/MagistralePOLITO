---
marp: true
theme: default
paginate: true
size: 16:9
footer: "Routing © see page 2"
style: |
  section { font-size: 26px; }
  h1, h2 { color: #0066c8; }
  section.lead { text-align: center; justify-content: center; }
  section.lead h1 { font-size: 64px; }
  section ul li::marker { color: #0066c8; }
  section ul ul li::marker { color: #e00000; }
  section ul ul ul li::marker { color: #3333bb; }
  table { font-size: 22px; }
  .red { color: #c00000; }
  .small { font-size: 20px; }
  pre { font-size: 20px; }
---

<!-- _class: lead -->
<!-- _paginate: false -->
<!-- _footer: "" -->

# Routing Essentials

Tecnologie e Servizi di Rete

*Alessio Sacco, Guido Marchetto*

<span class="small">*part of the slides adapted from material by Jim Kurose</span>

---

## Copyright Notice

- This set of transparencies, hereinafter referred to as slides, is protected by copyright laws and provisions of International Treaties. The title and copyright regarding the slides (including, but not limited to, each and every image, photography, animation, video, audio, music and text) are property of the authors specified on page 1.
- The slides may be reproduced and used freely by research institutes, schools and Universities for non-profit, institutional purposes. In such cases, no authorization is requested.
- Any total or partial use or reproduction (including, but not limited to, reproduction on magnetic media, computer networks, and printed reproduction) is forbidden, unless explicitly authorized by the authors by means of written license.
- Information included in these slides is deemed as accurate at the date of publication. Such information is supplied for merely educational purposes and may not be used in designing systems, products, networks, etc. In any case, these slides are subject to changes without any previous notice. The authors do not assume any responsibility for the contents of these slides (including, but not limited to, accuracy, completeness, enforceability, updated-ness of information hereinafter provided).
- In any case, accordance with information hereinafter included must not be declared.
- In any case, this copyright notice must never be removed and must be reported even in partial uses.

---

## Outline

- Introduction and Taxonomy
  - Centralized routing
  - Distributed routing
    - Distance Vector algorithms
    - Link State algorithms
- Internet Routing Architecture
  - Intra-AS Routing protocols
  - Inter-AS Routing

---

<!-- _class: lead -->

# Introduction and Taxonomy

---

## Routing

- Determination of (optimal) path from source to destination for packet transmission in a computer network
- Based on routing algorithms and protocols
- It is a *control plane* operation

<!-- Figure: routers with "Routing Algorithm" in the control plane, local forwarding tables (header → output) in the data plane -->

---

## Forwarding

- Transmission of packets from one network device (router) to the next hop in their route
  - no real-time decision-making, just routing table look-up
  - next-hop choice predetermined by a routing algorithm and written in the routing table
- It is a *data plane* operation

<!-- Figure: local forwarding table (header → output: 0100→3, 0110→2, 0111→2, 1001→1) in the data plane -->

---

## Forwarding and Routing

1. Routing
2. Forwarding

<!-- Figure: network with nodes A, B, C, D, E, F. Each link is labelled with the destinations reachable through it, e.g.:
- A→B: B,D   B→A: A,C,E,F
- A→C: C,D,F   C→A: A,B
- A→E: E,F   E→A: A,B
- C→D: B,D   D→C: A,C,E,F
- C→E: E   E→C: C,D
- C→F: F   F→C: C,A,B,D
- E→F: F   F→E: E,A,B
- B→D: C,D,F   D→B: A,B
A host attached to E asks "B ?" → forwarding by table look-up. "Equivalent paths" are highlighted at C (A,B / B,D). -->

---

## Forwarding Procedures

- Forwarding by Network Address (most common)
- Label Swapping
  - e.g., MPLS (see later)
- Source Routing (rarely used)
  - The sender host writes the entire path in the packet
    - The sender must know the topology of the network
      - Often, source-routing technologies offer the possibility to calculate dynamically the route
  - End-users should interact with the users, instead of dealing with network internals
- Note: Historically the difference between routing and forwarding was not clear, hence the confusion in the name of these algorithms

---

## Forwarding Process

- Routing Information Base (RIB): classical routing table, listing all the destinations present in the network
- Forwarding Information Base (FIB): same table, but rearranged in a way to speed up the processing of the packets (fast lookup)

- Forwarding Phases:
  - Next-hop/output port selection (using routing tables)
  - Switching: transfer to output port
  - Transmission

---

## Routing Algorithm Classification

- Non-adaptive algorithms (static)
  - Fixed Directory routing (static routing)
  - Random Walk, Flooding, Selective Flooding

- Adaptive algorithms (dynamic)
  - Central Routing
  - Isolated Routing
    - Hot Potato, Backward Learning
  - Distributed Routing
    - Distance Vector
    - Link State

---

## Non-adaptive Algorithms

- Fixed Directory routing
  - Static routing
  - Manual configuration
- (Selective) flooding and similar
  - Random
    - Randomly select an output port
  - Flooding
    - Forward on any output port (except the one on which the PDU was received)
  - Deflection or «hot potato»
    - Used on regular topologies
    - If the correct port is available, route on it. If busy, select an available (non optimal) port

---

## Fixed Directory Routing

- Admin has full control
- Error prone
- Does not adapt to topology changes

Topology: A — B — C — D, A — E — C

| Node | Routing table |
|------|---------------|
| A | B,D → ; E,C ↓ |
| B | A,E ← ; C,D → |
| C | A,B ← ; D → ; E ↓ |
| D | A,B,C,E ← |
| E | A,B ← ; C,D → |

---

## Static Routing find applications at the edge

- **Core** (R1–R7): dynamic routing, exchange of routing information
- **Edge** (stub networks attached to R1, R3, R6): static routing
  - Single path toward "the rest of the world"
  - No dynamic routing information

<!-- Figure: core cloud with routers R1..R7; edge clouds attached to R3, R1, R6 -->

---

## Adaptive Algorithms

- Centralized Routing
- Isolated Routing
- Distributed Routing
  - Distance Vector
  - Link State

---

## Centralized Routing

- One node (Routing Control Center, RCC) collects info from all other nodes
- Computes the path
- Distributes to all nodes

<!-- Figure: nodes A, B, C, D connected to RCC. A says "My neighbors are B to the right and C down there"; RCC replies "Routing: B to the right, C and D are below"; RCC holds the topology graph A-B, A-C, B-D, C-D -->

---

## Centralized Routing: PROs

- Routing Control Center (RCC)
  - Calculates and distributes routing tables
  - Needs information from all nodes
  - Optimizes performance
  - Simplifies troubleshooting

---

## Centralized Routing: CONs

- RCC is single point of failure
- RCC is bottleneck
  - Significant network load in proximity of RCC
- Not suitable for highly dynamic networks

---

## Isolated Routing

- Each node decides independently
- Opposite behavior compared to centralized routing
  - There is no RCC and each node chooses the path autonomously without exchanging information with the other routers
- No exchange of information
- E.g., Backward Learning
  - IEEE 802.1D switches

---

## Distributed Routing

- Routers co-operate in exchanging connectivity information
- Each router decides independently, but <span class="red">coherently</span>
- Combines advantages of isolated and centralized routing
- Two big families:
  - Distributed Routing with Partial Information
    - Distance Vector algorithms
  - Distributed Routing with Global Information
    - Link State algorithms

---

## What does a routing algorithm do?

- In the most common routing algorithms (e.g., Distance Vector, Link State), each router
  - 1) Generates information about the reachability of local networks
    - E.g., Router R1 tells the rest of the network that NetA exists and it is reachable through it
  - 2) Receives information about the reachability of remote networks
    - E.g., Router R1 is told that NetB and NetC exist and are reachable through R2
  - 3) Propagates information about the reachability of remote networks
    - E.g., Router R2 tells that NetB and NetC exist and are reachable through it
- Each router can enable only one direction among (1) and (2)

<!-- Figure: Network A — R1 — R2 — ... — Network B / Network C. "Network A is active and reachable through R1" →; ← "Networks B,C are active and reachable through R2" -->

---

## Routing algorithms: choosing criteria

- Objectives
  - Network coherence: avoid loops, "black holes", etc.
  - Algorithm must operate automatically
- Optimality
  - Preferred way to achieve consistency
  - Metrics: criteria used to measure the optimality

*Example of consistency: "send always the packet clockwise"* (ring A–B–D–C)

---

## Metrics (1)

- Measure how good a path is by looking at its cost
  - When comparing two paths, the one with the lowest cost is preferred
  - Possible criteria:
    - Minimum distance (e.g., number of hops)
    - Minimum delay
    - More criteria mixed together with specific weights
    - There may be contrasting parameters (e.g., maximization of network usage and minimization of delays at the same time)

---

## Metrics (2)

- Metrics and Complexity
  - More criteria → The algorithm becomes more complex, and may require more resources at run-time
  - Please remember that routers are there to forward user traffic, not to calculate paths
- Metrics and Stability
  - Some metrics may cause instability problems
  - E.g., metric based on network load
  - Route flapping may be an important issue
    - Route flapping: the frequent change of preferred routes
    - Route flapping → frequent transients → connectivity issues

---

## Distance Vector Algorithm

- Every node periodically exchanges with adjacent nodes a <span class="red">Distance Vector</span>, containing
  - Reachable destinations
  - Current distance to each destination
    - E.g., number of hops on the path
- Each node maintains two data structures:
  - <span class="red">Distance Table (DT)</span>: lists costs to any known destination <span class="red">through each neighbor (next hop)</span>
  - Routing Table (RT): lists costs and next hops of <span class="red">selected</span> routes to each destination
- A Distance Vector contains the same information as the RT, minus the next hop
- Nodes compare the received vector with the current DT and RT and modify them
  - Adding new destinations
  - Modifying routing if new paths are shorter
  - Modifying costs if needed
- Bellman–Ford algorithm

---

## Distance vector algorithm

Based on *Bellman-Ford* (BF) equation (dynamic programming):

**Bellman-Ford equation**

Let D<sub>x</sub>(y): cost of least-cost path from x to y. Then:

### D<sub>x</sub>(y) = min<sub>v</sub> { c<sub>x,v</sub> + D<sub>v</sub>(y) }

- min taken over all neighbors v of x
- c<sub>x,v</sub>: direct cost of link from x to v
- D<sub>v</sub>(y): v's estimated least-cost-path cost to y

---

## Bellman-Ford Example

Suppose that u's neighboring nodes x, v, w know that for destination z:
D<sub>v</sub>(z) = 5, D<sub>w</sub>(z) = 3, D<sub>x</sub>(z) = 3

Link costs: u–v 2, u–x 1, u–w 5, v–x 2, v–w 3, x–w 3, x–y 1, w–y 1, w–z 5, y–z 2

Bellman-Ford equation says:

D<sub>u</sub>(z) = min { c<sub>u,v</sub> + D<sub>v</sub>(z), c<sub>u,x</sub> + D<sub>x</sub>(z), c<sub>u,w</sub> + D<sub>w</sub>(z) }
= min { 2 + 5, 1 + 3, 5 + 3 } = **4**

*node achieving minimum (x) is next hop on estimated least-cost path to destination (z)*

---

## Distance Table

- Structure of Distance Table in every node:
  - One row for each possible destination
  - One column for each adjacent node
- Element of node X's DT, for destination Z through adjacent node Y
  - Cost of reaching Z from X, using Y as next hop

D<sup>X</sup>(Z,Y) = c(X,Y) + min<sub>w</sub> { D<sup>Y</sup>(Z,w) }

(Source = X, Destination = Z, Next hop = Y)

---

## Distance Table: example

Topology: A–B 7, B–C 1, A–E 1, B–E 8, C–D 2, E–D 2

- D<sup>E</sup>(C,D) = c(E,D) + min<sub>w</sub>{D<sup>D</sup>(C,w)} = 2+2 = 4
- D<sup>E</sup>(A,D) = c(E,D) + min<sub>w</sub>{D<sup>D</sup>(A,w)} = 2+3 = 5 &nbsp; <span class="red">loop!</span>
- D<sup>E</sup>(A,B) = c(E,B) + min<sub>w</sub>{D<sup>B</sup>(A,w)} = 8+6 = 14 &nbsp; <span class="red">loop!</span>

Cost to .. Via …

| D<sup>E</sup>() | A | B | D |
|---|---|---|---|
| **A** | **1** | 14 | 5 |
| **B** | 7 | 8 | **5** |
| **C** | 6 | 9 | **4** |
| **D** | 4 | 11 | **2** |

---

## From DT to RT

| D<sup>E</sup>() | A | B | D |
|---|---|---|---|
| **A** | **1** | 14 | 5 |
| **B** | 7 | 8 | **5** |
| **C** | 6 | 9 | **4** |
| **D** | 4 | 11 | **2** |

→

| Destination | Next Hop, Cost |
|---|---|
| A | A,1 |
| B | D,5 |
| C | D,4 |
| D | D,2 |

---

## Sample Scenario

Topology: A–B, A–D, B–D, B–E, B–C, C–E, D–E

Routing information stored by A:

| Loc (A) | DV (B) | DV (D) |
|---|---|---|
| A, 0 | A, 1 | A, 1 |
| | B, 0 | B, 1 |
| | C, 1 | C, 2 |
| | D, 1 | D, 0 |
| | E, 1 | E, 1 |

---

## Distance Vector Merging and Generation

A reaches B via line A1 and D via line A2.

| Loc (A) | DV (B) (from A1) | DV (D) (from A2) | ROUT. TABLE (A) | DV (A) |
|---|---|---|---|---|
| A, 0 | ~~A, 1~~ | ~~A, 1~~ | A, local, 0 | A, 0 |
| | B, 0 | ~~B, 1~~ | B, A1, 1 | B, 1 |
| | C, 1 | ~~C, 2~~ | C, A1, 2 | C, 2 |
| | ~~D, 1~~ | D, 0 | D, A2, 1 | D, 1 |
| | E, 1 (dotted) | E, 1 | E, A2, 2 | E, 2 |

---

## Topology Change

Link A1 (A–B) fails → **DV (B) is void!**

| Loc (A) | DV (B) | DV (D) | ROUT. TABLE (A) | DV (A) |
|---|---|---|---|---|
| A, 0 | ~~void~~ | ~~A, 1~~ | A, local, 0 | A, 0 |
| | | B, 1 | B, A2, 2 | B, 2 |
| | | C, 2 | C, A2, 3 | C, 3 |
| | | D, 0 | D, A2, 1 | D, 1 |
| | | E, 1 | E, A2, 2 | E, 2 |

---

## Example: Cold Start

Topology: A–B (A1/B1), A–D (A2/D1), B–D (B2/D2), B–E (B3/E2), B–C (B4/C1), C–E (C2/E3), D–E (D3/E1)

<div class="small">

**Initially:** every node only knows itself: `X,loc,0`

**A sends its DV:** RT(B) = A,B1,1 · B,loc,0 — RT(D) = A,D1,1 · D,loc,0

**B and D send their DVs:**
RT(A): A,loc,0 · B,A1,1 · D,A2,1
RT(B): A,B1,1 · B,loc,0 · D,B2,1
RT(C): A,C1,2 · B,C1,1 · C,loc,0
RT(D): A,D1,1 · B,D2,1 · D,loc,0
RT(E): A,E2,2 · B,E2,1 · D,E1,1 · E,loc,0

**All send their DVs … (converged):**
RT(A): A,loc,0 · B,A1,1 · C,A1,2 · D,A2,1 · E,A2,2
RT(B): A,B1,1 · B,loc,0 · C,B4,1 · D,B2,1 · E,B3,1
RT(C): A,C1,2 · B,C1,1 · C,loc,0 · D,C2,2 · E,C2,1
RT(D): A,D1,1 · B,D2,1 · C,D2,2 · D,loc,0 · E,D3,1
RT(E): A,E2,2 · B,E2,1 · C,E3,1 · D,E1,1 · E,loc,0

</div>

---

## Issues

- Black Hole
  - A router does no longer know where a destination is, even if it is still reachable through an alternate path → traffic for this destination is discarded
  - DoS attack by malicious node advertising impossibly short, non-existent routes to attract traffic, which is then discarded
- Count to infinity
  - Misalignment of Routing Tables due to slow convergence time of the Distance Vector algorithm and inconsistent information at different nodes
- Bouncing Effect
  - (Temporary) Loop caused by inconsistent Routing Tables following a link failure

**Common Reason: lack of information on the global topology**

---

## Count to Infinity

Topology: A —A1—B1— B —B2—C1— C. Link A–B fails.

<div class="small">

**B:** DV(A) is void. DV(C) = A,2 · B,1 · C,0 → RT(B) = A,B2,**3** · B,loc,0 · C,B2,1

**C (before):** RT(C) = A,C1,2 · B,C1,1 · C,loc,0

**B sends DV** (A,3 · B,0 · C,1) → RT(C) = A,C1,**4** · B,C1,1 · C,loc,0

**C sends DV** (A,4 · B,1 · C,0) → RT(B) = A,B2,**5** · B,loc,0 · C,B2,1

**Count to Infinity!**

</div>

---

## Bouncing Effect

Same scenario: A —A1—B1— B —B2—C1— C, link A–B failed.

- B now believes A is reachable via C with cost 3: RT(B) = A,B2,3
- B sends its DV to C → RT(C) = A,C1,4
- Packets "To: A" bounce between B and C

<!-- Figure: three packets "To: A" bouncing on the B–C link -->

---

## (Partial) solutions

- Split Horizon
- Path Hold Down
- Route Poisoning

---

## Split Horizon

> *"If C reaches destination A through B, it is useless for B trying to reach A through C"*

Topology: A —A1—B1— B —B2—C1— C —C2—D1— D

- DV (C → C1) = C,0 · D,1 (nothing about A, B)
- DV (C → C2) = A,2 · B,1 · C,0
- RT(B) = B,loc,0 · C,B2,1 · D,B2,2

---

## Split Horizon

- Prevents loops between two nodes
- Speeds up convergence
- "Personalized" DVs to neighbors
  - DV of C to B does not contain destinations reached through B
- In actual implementations, route has to expire (e.g., A in DV from D)

---

## Path Hold Down

*If link L fails, all destinations reachable through link L are considered unreachable for a certain period of time (i.e., no routes to them are computed)*

Topology: A —A1—B1— B —B2—C1— C —C2—D1— D

<div class="small">

**B:** DV(A) void. DV(C) = ~~A,2~~ (**Quarantine!**) · B,1 · C,0 · D,1 → RT(B) = B,loc,0 · C,B2,1 · D,B2,2

**C:** DV(D) = A,3 · B,2 · C,1 · D,0 → RT(C) = A,C2,4 · B,C1,1 · C,loc,0 · D,C2,1 — *still Count to Infinity!*

</div>

---

## Path Hold Down

- High convergence time for the examined node (even with an alternate path)
- The router that noted the fault may not participate to any loop at least until the timeout of Hold Down timer

---

## How to react to Cost Increase?

- <span class="red">When routes have increasing costs, routing loops may happen</span>
- Cost-increasing routes in DVs are not used
  - e.g., two back-to-back advertisements show a cost increase
- May be combined with Path Hold Down
- CON: Might block routes with legitimate cost increase

---

## Split Horizon with Poisonous Reverse

- An invalid route is <span class="red">advertised at infinite distance/cost</span> instead of just omitting it
  - It can substitute or complement Path Hold Down
- More aggressive
- Only advantage: faster convergence
- No need to wait for route expiration

Topology: A —A1—B1— B —B2—C1— C —C2—D1— D

- DV (C → C1) = A,inf · B,inf · C,0 · D,1
- DV (C → C2) = A,2 · B,1 · C,0 · D,inf
- RT(B) = B,loc,0 · C,B2,1 · D,B2,2

---

## Distance Vector in real networks: example

Topology: Net A, Net B — R1 — Net E — R2 — Net C, Net D

| | Without Split Horizon | With Split Horizon |
|---|---|---|
| **DV (R1)** | Net A,1 · Net B,1 · Net C,2 · Net D,2 · Net E,1 | Net A,1 · Net B,1 · Net E,1 |
| **DV (R2)** | Net A,2 · Net B,2 · Net C,1 · Net D,1 · Net E,1 | Net C,1 · Net D,1 · Net E,1 |

---

## Bottom Line

- PROs:
  - Simple to implement and deploy
  - Very little configuration
- CONs:
  - Exponential worst-case complexity and convergence time O(n²)
  - Routers do not know the network topology
  - e.g., B cannot distinguish between: A–B–C (chain) and A–B–C with an additional A–C link (triangle)
  - Convergence limited by slower links and routers set pace
  - Complex tuning and troubleshooting
  - Large routing traffic (and storage)
    - Not suitable for large complex networks

---

## Path Vector

- Nodes exchange dynamically-updated path information
- Easy to detect loops in the vector
- Increased overhead

Topology: A —A1—B1— B —B2—C1— C —C2—D1— D, plus A —A2— C

| Loc (A) | PV (B) | PV (C) | RT (A) | PV (A) |
|---|---|---|---|---|
| A, 0 | A, 1, [B] | A, 1, [C] | A, loc, 0 | A, 0, [-] |
| | B, 0, [-] | B, 1, [B] | B, A1, 1 | B, 1, [A] |
| | C, 1, [B] | C, 0, [-] | C, A2, 1 | C, 1, [A] |
| | D, 2, [B,C] | D, 1, [D] | D, A2, 2 | D, 2, [A,C] |

---

## Link State algorithm

- Every node sends cost info (status) of each link in broadcast to all other nodes
  - Implemented using (selective) flooding among routers
- Every node builds the network topology, knowing all link costs
- Every node computes minimum cost path (paths) toward every other node
  - info stored in the routing table
- Dijkstra algorithm is used to compute the optimal path
  - Iterative algorithm: after *k* iterations the minimum cost path toward *k* destinations are obtained
  - Only works for positive costs

---

## Link State Database

Topology: A–B, A–D, B–D, B–E, B–C, C–E, D–E (all costs 1)

Stored by each Node:

| LS (A) | LS (B) | LS (C) | LS (D) | LS (E) |
|---|---|---|---|---|
| B, 1 | A, 1 | B, 1 | A, 1 | B, 1 |
| D, 1 | C, 1 | E, 1 | B, 1 | C, 1 |
| | D, 1 | | E, 1 | D, 1 |
| | E, 1 | | | |

---

## Dijkstra Algorithm

- Low complexity: L + N · log(N)
  - L: number of links
  - N: number of nodes
- Shortest Path First
  - The next node "nearest" to the root is identified
  - Its next hop is inserted into the routing table
- A new paper in 2025 achieved: N · log N
- Bellman-Ford (typically used in Distance Vector): N · L
  - Dijkstra's algorithm is more scalable than Bellman-Ford

---

## Dijkstra: example

Link costs: A–B 2, A–C 5, A–D 1, B–C 3, B–D 2, C–D 3, C–E 1, C–F 5, D–E 1, E–F 2

| Step | start N | D(B),p(B) | D(C),p(C) | D(D),p(D) | D(E),p(E) | D(F),p(F) |
|---|---|---|---|---|---|---|
| 0 | A | 2,A | 5,A | **1,A** | ∞ | ∞ |
| 1 | AD | 2,A | 4,D | | **2,D** | ∞ |
| 2 | ADE | **2,A** | 3,E | | | 4,E |
| 3 | ADEB | | **3,E** | | | 4,E |
| 4 | ADEBC | | | | | **4,E** |
| 5 | ADEBCF | | | | | |

| Destination | Next hop, cost |
|---|---|
| B | B, 2 |
| C | D, 3 |
| D | D, 1 |
| E | D, 2 |
| F | D, 4 |

---

## Routing tree

- Each node has the same LS database
  - However, each node has a different routing tree to the destinations
    - Spanning Tree Protocol (L2 networks): all the nodes share the same routing tree
    - Better distribution of the traffic (reasonably, no unused links)
  - Obviously, the routing tree is consistent between different nodes

<!-- Figure: two copies of the same graph (A–B 2, A–C 1, B–D 3, C–D 3, C–E 2, D–F 2, E–F 3) with the routing tree rooted at A (left) and at D (right) highlighted -->

---

## Link State Generation

- In principle: when there is a topology change
  - Allows a better utilization of the network
    - Does not consume network bandwidth
- Actual protocols: LS are generated periodically (with very low frequency)
  - Increased reliability
    - What about if a LS, for some reasons, is lost?

---

## PROs

- Rapid Convergence
  - LSs spread quickly
  - No intermediate processing
- Limited Routing Traffic and Storage
  - Link states are small
  - Fast and efficient neighbor greeting
- It rarely generates loops
- Simple to understand and troubleshoot
  - All nodes have identical databases

---

## CONs

- High implementation complexity
  - Selective flooding
  - First implementation took several years
- Protocols with complex configuration

---

<!-- _class: lead -->

# Internet Routing Architecture

---

## Routing Protocols

- Protocols that allow routers to exchange information on the network and determine the best route to each destination
  - Uses routing algorithms
- Define metric(s) and their encoding in packets
- Specific timing
- Problem: what is the operational domain of the protocol?
  - A subnet?
  - An operator's network?
  - A country?
  - The Internet at large?

<!-- Figure: protocol stack (Telnet/FTP/SMTP/HTTP, RTP/SNMP, NFS/XDR/RPC over TCP/UDP over IP with ARP, IGMP, ICMP) with "Routing protocols" highlighted next to IP -->

---

## Making routing scalable

**<span class="red">Scale:</span>** with billions of destinations:

- can't store all destinations in routing tables!
- routing table exchange would swamp links!
- our routing description thus far:
  - idealized
  - all routers identical
  - network "flat"
  - … not true in practice

**<span class="red">administrative autonomy</span>**

- internet = network of networks
- each network admin may want to control routing in its own network

---

## Autonomous System

- A set of subnets grouped based on
  - Topology
  - Organizational criteria
- E.g., the subnets of a large internet service provider
- Administration
  - Autonomous internal routing choices
  - Negotiated external routing choices
- <u>Scalability</u>
  - Not all information propagated everywhere
- Identification: AS number
  - Two (or four) bytes
  - Assigned by IANA

---

## Internet approach to scalable routing

Aggregate routers into "<span class="red">autonomous systems</span>" (AS) (a.k.a. "domains")

- **Intra-AS routing**
  - routing among hosts, routers in same AS ("network")
  - all routers in AS must run same intra-domain protocol
- routers in different AS can run different intra-domain routing protocol
- **gateway router**: at "edge" of its own AS, has link(s) to router(s) in other AS'es

- **Inter-AS routing**
  - routing among AS'es
  - gateways perform inter-domain routing (as well as intra-domain routing)

---

## Interconnected ASes

- Forwarding table configured by both intra- and inter-AS routing algorithm
  - intra-AS routing determine entries for destinations within AS
  - inter-AS & intra-AS determine entries for external destinations

<!-- Figure: AS1 (1a,1b,1c,1d), AS2 (2a,2b,2c), AS3 (3a,3b,3c); the forwarding table at 1d is fed by both the Intra-AS routing algorithm and the Inter-AS routing algorithm -->

---

<!-- _class: lead -->

# Internet Routing Architecture

## Intra-AS Routing

---

## Inter-AS tasks

- suppose router in AS1 receives datagram destined outside of AS1:
  - router should forward packet to gateway router, but which one?

<span class="red">AS1 must:</span>

1. learn which destinations are reachable through AS2, which through AS3
2. propagate this reachability info to all routers in AS1

<span class="red">job of inter-AS routing!</span>

---

## Intra-AS Routing

- Also known as *<span class="red">interior gateway protocols (IGP)</span>*
- most common intra-AS routing protocols:
  - <span style="color:#bbb">RIP: Routing Information Protocol (obsolete)</span>
  - OSPF: Open Shortest Path First (IS-IS protocol essentially same as OSPF)
  - IGRP: Interior Gateway Routing Protocol (Cisco proprietary for decades, until 2016)

---

## OSPF (Open Shortest Path First)

- "open": publicly available
- uses link-state algorithm
  - link state packet dissemination
  - topology map at each node
  - route computation using Dijkstra's algorithm
- router floods OSPF link-state advertisements to all other routers in <span class="red">entire</span> AS
  - carried in OSPF messages directly over IP (rather than TCP or UDP)
  - link state: for each attached link
- <span class="red">IS-IS routing</span> protocol: nearly identical to OSPF

---

## OSPF "advanced" features

- <span class="red">security:</span> all OSPF messages authenticated (to prevent malicious intrusion)
- <span class="red">multiple</span> same-cost <span class="red">paths</span> allowed (only one path in RIP)
- for each link, multiple cost metrics for different <span class="red">TOS</span> (e.g., satellite link cost set low for best effort ToS; high for real-time ToS)
- integrated uni- and <span class="red">multi-cast</span> support:
  - Multicast OSPF (MOSPF) uses same topology database as OSPF
- <span class="red">Hierarchical</span> OSPF in large domains

---

## Hierarchical OSPF

<!-- Figure: a backbone containing a boundary router and backbone routers; area border routers connect the backbone to area 1, area 2 and area 3, each containing internal routers -->

- **boundary router**
- **backbone router**
- **area border routers**
- **internal routers**
- Areas 1, 2, 3 attached to the backbone

---

## Hierarchical OSPF

- <span class="red">two-level hierarchy:</span> local area, backbone.
  - link-state advertisements only in area
  - each node has detailed area topology; only know direction (shortest path) to nets in other areas.
- <span class="red">area border routers:</span> "summarize" distances to nets in own area, advertise to other Area Border routers.
- <span class="red">backbone routers:</span> run OSPF routing limited to backbone.
- <span class="red">boundary routers:</span> connect to other AS'es

---

<!-- _class: lead -->

# Internet Routing Architecture

## Inter-AS Routing

---

## Why different Intra-, Inter-AS routing ?

<span class="red">policy:</span>

- inter-AS: admin wants control over how its traffic routed, who routes through its net.
- intra-AS: single admin, so no policy decisions needed

<span class="red">scale:</span>

- hierarchical routing saves table size, reduced update traffic

<span class="red">performance:</span>

- intra-AS: can focus on performance
- inter-AS: policy may dominate over performance

---

## Example: economic reasons

- A network operator may prefer a longer path because of economic reasons

<!-- Figure: NetOp A, NetOp B, NetOp C. Direct A–C link: "Better (but more expensive) link between A and C". Path A–B–C: "Worse (but cheaper) path between A and C". Traffic from A to C goes via B. -->

> Sometimes we may prefer longer (but **cheaper**!) paths to best paths

---

## Example: security reasons

- A network operator can represent a security threat for the traffic of another network operator
  - Network operator A would like to avoid its traffic toward E to go through B, as that network operator is not trusted

<!-- Figure: NetOp A, B, C, D, E. Traffic from A to E goes A–C–D–E instead of A–B–E -->

> Sometimes we may prefer longer (but **safer**!) paths to best paths

---

## Example: route hiding

- Inter-AS routing protocol can propagate "partial" connectivity
  - Some paths are not propagated to the other party
- In any case, routers must be protected from actual traffic through appropriate Access Control Lists (ACLs)

<!-- Figure: NetOp A and NetOp B are directly linked, but the direct A–B connection is not used (no traffic allowed); both only advertise "A–B" to NetOp C, while internally they know A–B–C -->

---

## Solution: a new class of routing protocols

Inputs to the **Decision process**:

- **Network connectivity** (i.e., network routes): *"Route to A available through B (cost 2) and C (cost 3)"*
- **User policies** (i.e., preferred/discouraged routes): *"Network operator B is very expensive; prefer routes that go through C"*

→ **Actual routing table**: *"Routes to D go through C (cost 3)"*

*This is a partial view of the solution: see next slides for the complete picture*

---

## Internet inter-AS routing: BGP

- <span class="red">BGP (Border Gateway Protocol):</span> the de facto inter-domain routing protocol
  - "glue that holds the Internet together"
- BGP provides each AS a means to:
  - obtain subnet reachability information from neighboring ASes (eBGP)
  - propagate reachability information to all AS-internal routers (iBGP)
  - determine "good" routes to other networks based on reachability information and policy
- Not necessarily shorter path
  - Choice based on policies
  - Reflect agreements among ASs
- allows subnet to advertise its existence to rest of Internet: <span style="color:#1a1a9a">"I am here"</span>
- destinations can be aggregated
  - 195.1.2.0/24 and 195.1.3.0/24 can be announced as 195.1.2.0/23

---

## eBGP, iBGP connections

<!-- Figure: AS 1 (1a,1b,1c,1d), AS 2 (2a,2b,2c,2d), AS 3 (3a,3b,3c,3d). Thick dashed red lines = eBGP connectivity (1c–2a, 2c–3a); thin dashed blue lines = iBGP connectivity (full mesh inside each AS) -->

- eBGP connectivity: between ASes (1c–2a, 2c–3a)
- iBGP connectivity: inside each AS
- gateway routers run both eBGP and iBGP protocols

---

## BGP basics

- <span class="red">BGP session</span>: two BGP routers ("peers") exchange BGP messages over semi-permanent TCP connection:
  - advertising <span class="red">paths</span> to different destination network prefixes (BGP is a "path vector" protocol)
- when AS3 gateway router 3a advertises path <span class="red">AS3,X</span> to AS2 gateway router 2c:
  - AS3 <span class="red">promises</span> to AS2 it will forward datagrams towards X

<!-- Figure: AS1, AS2, AS3; X attached to AS3. BGP advertisement: AS3, X from 3a to 2c -->

---

## Path attributes and BGP routes

- advertised prefix includes BGP attributes
  - prefix + attributes = "route"
- two important attributes:
  - <span style="color:#1a1a9a">AS-PATH:</span> list of ASes through which prefix advertisement has passed
  - <span style="color:#1a1a9a">NEXT-HOP:</span> indicates specific internal-AS router to next-hop AS
- <span class="red">Policy-based routing:</span>
  - gateway receiving route advertisement uses <span class="red">import policy</span> to accept/decline path (e.g., never route through AS Y).
  - AS policy also determines whether to <span class="red">advertise</span> path to other neighboring ASes

---

## BGP messages

- BGP messages exchanged between peers over TCP connection
- BGP messages:
  - <span class="red">OPEN:</span> opens TCP connection to remote BGP peer and authenticates sending BGP peer
  - <span class="red">UPDATE:</span> advertises new path (or withdraws old)
  - <span class="red">KEEPALIVE:</span> keeps connection alive in absence of UPDATES; also ACKs OPEN request
  - <span class="red">NOTIFICATION:</span> reports errors in previous msg; also used to close connection

---

## BGP path advertisement

- AS2 router 2c receives path advertisement <span class="red">AS3,X</span> (via eBGP) from AS3 router 3a
- Based on AS2 policy, AS2 router 2c accepts path AS3,X, propagates (via iBGP) to all AS2 routers
- Based on AS2 policy, AS2 router 2a advertises (via eBGP) path <span class="red">AS2, AS3, X</span> to AS1 router 1c

<!-- Figure: 3a → 2c "AS3,X"; 2c → 2a, 2b, 2d via iBGP; 2a → 1c "AS2,AS3,X" -->

---

## BGP, OSPF, forwarding table entries

*Q: how does router set forwarding table entry to distant prefix?*

- recall: 1a, 1b, 1d learn about dest X via iBGP from 1c: "path to X goes through 1c"
- 1d: OSPF intra-domain routing: to get to 1c, forward over outgoing local interface 1

| dest | interface |
|---|---|
| … | … |
| X | 1 |
| … | … |

<!-- Figure: AS1 with 1a, 1b, 1c, 1d; local link interfaces at 1a, 1d; AS2; AS3 with X; advertisements AS3,X and AS2,AS3,X -->

---

## BGP, OSPF, forwarding table entries

*Q: how does router set forwarding table entry to distant prefix?*

- recall: 1a, 1b, 1d learn about dest X via iBGP from 1c: "path to X goes through 1c"
- 1d: OSPF intra-domain routing: to get to 1c, forward over outgoing local interface 1
- 1a: OSPF intra-domain routing: to get to 1c, forward over outgoing local interface 2

| dest | interface |
|---|---|
| … | … |
| X | 2 |
| … | … |

---

## BGP path advertisement

- Gateway router may learn about multiple paths to destination:
  - AS1 gateway router 1c learns path AS2,AS3,X from 2a
  - AS1 gateway router 1c learns path AS3,X from 3a
  - Based on policy, AS1 gateway router 1c chooses path AS3,X, and advertises path within AS1 via iBGP

---

## BGP route selection

- Router may learn about more than one route to destination AS, selects route based on:
  1. local preference value attribute: policy decision
  2. shortest AS-PATH
  3. closest NEXT-HOP router: hot potato routing
  4. additional criteria

---

## Problems: BGP Hijacking

- A **BGP hijack** happens when an AS falsely originates someone else's IP prefix
  - other networks believe that AS is the "right" path for that traffic.
- The attacker (or misconfigured AS) announces a prefix, often **more specific than the legitimate one** (e.g., /24 vs /23), and BGP's "longest prefix match" makes most of the Internet send traffic to the wrong place.
- Common causes
  - Misconfiguration (wrong prefix, missing filters), compromised routing/registry accounts, or deliberate malicious attacks to intercept, inspect, or blackhole traffic.
  - Famous 2008 Pakistani incident involving YouTube
- Typical effects
  - Traffic detoured through the hijacker, leading to outages, performance degradation, eavesdropping/Man-in-the-Middle, or full blackholing of a service or region.
- Mitigations: Prefix-filtering by upstreams, origin validation, max-prefix / max-length checks, and better operational hygiene at ISPs and IXPs.

---

## Hot Potato Routing

- 2d learns (via iBGP) it can route to X via 2a or 2c
- *hot potato routing:* choose local gateway that has least intra-domain cost (e.g., 2d chooses 2a, even though more AS hops to *X*): don't worry about inter-domain cost!
- BGP would however select (AS3, X) based on criterium 2

<!-- Figure: AS2 with OSPF link weights: 2a–2d 201, 2b–2d 152, 2b–2c 112, 2c–2d 263; advertisements AS1,AS3,X (via 2a) and AS3,X (via 2c) -->

---

## BGP Connection Types

- There are two types of interconnections:

- <span class="red">Transit</span>: an ISP can provide reachability to the entire Internet for another endpoint (e.g., enterprise, content or application provider, residential broadband provider, etc.).
  - The endpoint entity pays the ISP to carry traffic to and from the Internet.
- <span class="red">Peering</span>: The networks interconnect to exchange only traffic that originates or terminates within their networks (including the networks of their customers, in the case of carriers and Tier 1 networks)
  - <span class="red">Public peering</span> through an internet exchange point (IXP) → Peering with *multiple* networks
  - <span class="red">Private peering</span>: networks interconnect to exchange only traffic that originates or terminates within their networks

---

## How about IPv6?

- Integrated Routing
  - A single protocol to advertise destinations of both protocol families

- Ships in the night
  - Each address family uses a distinct protocol
    - Protocols are completely independent one from the other

---

## Integrated Routing

- No need to duplicate mechanisms 👍
  - Advertisement messages
  - Fault detection

- Which family (IPv4, IPv6) will transport protocol messages?

- A new protocol: might have bugs hampering IPv4 operation 👎

- IPv4 and IPv6 topologies might be different 👎

---

## Ships in the night

- It is possible to use different routing protocols 👍
  - Tune choice to topology/scenario

- Smoother migration 👍

- Simpler troubleshooting 👍

- Duplicated mechanisms 👎

---

## IPv6 routing protocol options

| Protocol | Approach |
|---|---|
| Static | Ships in the night |
| RIPng | Ships in the night |
| EIGRP | Ships in the night |
| OSPFv3 | Ships in the night (Integrated routing is possible) |
| IS-IS | Integrated routing |
| MP-BGP | Both (configuration-dependent); "Integrated Routing" is the most commonly deployed because of practicality: BGP process identified by AS number, which is the same for both IPv4 and IPv6. |

<!-- Figure: AS 1 — BGP — AS 2, where AS 2 internally runs RIPng / OSPFv6 / IS-IS / EIGRP -->
