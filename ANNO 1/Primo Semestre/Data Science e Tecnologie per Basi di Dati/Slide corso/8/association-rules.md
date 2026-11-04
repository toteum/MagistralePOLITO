---
marp: true
theme: default
size: 4:3
paginate: true
math: katex
footer: "Association Rules Fundamentals — E. Baralis, S. Chiusano — DBMG, Politecnico di Torino"
style: |
  section { font-size: 24px; padding: 40px 50px; }
  section h1 { color: #1f3a93; font-size: 1.5em; border-bottom: 3px solid #cfe8c7; padding-bottom: 4px; margin-bottom: 10px; }
  section table { font-size: 0.72em; margin: 6px 0; }
  section th { background: #1f3a93; color: #fff; }
  section pre { font-size: 0.62em; line-height: 1.25; }
  section.lead { text-align: center; justify-content: center; }
  section.lead h1 { font-size: 2.1em; border: none; }
  footer { font-size: 0.5em; }
---

<!-- _class: lead -->

# Association Rules Fundamentals

**Elena Baralis, Silvia Chiusano**  
Politecnico di Torino  
*Data Base and Data Mining Group of Politecnico di Torino (DBMG)*

---

# Association rules

- **Objective**
  - extraction of frequent correlations or pattern from a transactional database

**Tickets at a supermarket counter**

| TID | Items |
|---|---|
| 1 | Bread, Coke, Milk |
| 2 | Beer, Bread |
| 3 | Beer, Coke, Diapers, Milk |
| 4 | Beer, Bread, Diapers, Milk |
| 5 | Coke, Diapers, Milk |
| … | … |

- **Association rule:** diapers ⇒ beer
  - 2% of transactions contains both items
  - 30% of transactions containing diapers also contains beer

---

# Association rule mining

- A collection of transactions is given
  - a transaction is a set of items
  - items in a transaction are not ordered
- Association rule: **A, B ⇒ C**
  - A, B = items in the rule body
  - C = item in the rule head
- The ⇒ means co-occurrence
  - not causality
- Example: coke, diapers ⇒ milk

| TID | Items |
|---|---|
| 1 | Bread, Coke, Milk |
| 2 | Beer, Bread |
| 3 | Beer, Coke, Diapers, Milk |
| 4 | Beer, Bread, Diapers, Milk |
| 5 | Coke, Diapers, Milk |
| … | … |

---

# Transactional formats

- Association rule extraction is an exploratory technique that can be applied to any data type
- A transaction can be any set of items
  - Market basket data
  - Textual data
  - Structured data
  - …

---

# Transactional formats

- **Textual data**
  - A document is a transaction
  - Words in a document are items in the transaction
- Data example
  - Doc1: algorithm analysis customer data mining relationship
  - Doc2: customer data management relationship
  - Doc3: analysis customer data mining relationship social
- Rule example: **customer, relationship ⇒ data, mining**

---

# Transactional formats

- **Structured data**
  - A table row is a transaction
  - Pairs (attribute, value) are items in the transaction
- Data example

| Refund | Marital Status | Taxable Income | Cheat |
|---|---|---|---|
| No | Married | < 80K | No |

- Transaction: `Refund=no, MaritalStatus=married, TaxableIncome<80K, Cheat=No`
- Rule example: **Refund=No, MaritalStatus=Married ⇒ Cheat=No**

| Tid | Refund | Marital Status | Taxable Income | Cheat |
|---|---|---|---|---|
| 1 | Yes | Single | 125K | No |
| 2 | No | Married | 100K | No |
| 3 | No | Single | 70K | No |
| 4 | Yes | Married | 120K | No |
| 5 | No | Divorced | 95K | Yes |
| 6 | No | Married | 60K | No |
| 7 | Yes | Divorced | 220K | No |
| 8 | No | Single | 85K | Yes |
| 9 | No | Married | 75K | No |
| 10 | No | Single | 90K | Yes |

*Example from: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006*

---

# Definitions

- **Itemset** is a set including one or more items
  - Example: {Beer, Diapers}
- **k-itemset** is an itemset that contains k items
- **Support count (#)** is the frequency of occurrence of an itemset
  - Example: #{Beer,Diapers} = 2
- **Support** is the fraction of transactions that contain an itemset
  - Example: sup({Beer, Diapers}) = 2/5
- **Frequent itemset** is an itemset whose support is greater than or equal to a *minsup* threshold

| TID | Items |
|---|---|
| 1 | Bread, Coke, Milk |
| 2 | Beer, Bread |
| 3 | Beer, Coke, Diapers, Milk |
| 4 | Beer, Bread, Diapers, Milk |
| 5 | Coke, Diapers, Milk |

---

# Rule quality metrics

- Given the association rule **A ⇒ B**
  - A, B are itemsets
- **Support** is the fraction of transactions containing both A and B

$$\frac{\#\{A,B\}}{|T|}$$

  - |T| is the cardinality of the transactional database
  - a priori probability of itemset AB
  - rule frequency in the database
- **Confidence** is the frequency of B in transactions containing A

$$\frac{sup(A,B)}{sup(A)}$$

  - conditional probability of finding B having found A
  - "strength" of the "⇒"

---

# Rule quality metrics: example

From itemset {Milk, Diapers} the following rules may be derived

| TID | Items |
|---|---|
| 1 | Bread, Coke, Milk |
| 2 | Beer, Bread |
| 3 | Beer, Coke, Diapers, Milk |
| 4 | Beer, Bread, Diapers, Milk |
| 5 | Coke, Diapers, Milk |

- Rule: **Milk ⇒ Diapers**
  - support: sup = #{Milk,Diapers} / #trans. = 3/5 = 60%
  - confidence: conf = #{Milk,Diapers} / #{Milk} = 3/4 = 75%
- Rule: **Diapers ⇒ Milk**
  - same support s = 60%
  - confidence: conf = #{Milk,Diapers} / #{Diapers} = 3/3 = 100%

---

# Association rule extraction

- Given a set of transactions T, association rule mining is the extraction of the rules satisfying the constraints
  - support ≥ *minsup* threshold
  - confidence ≥ *minconf* threshold
- The result is
  - **complete** (all rules satisfying both constraints)
  - **correct** (only the rules satisfying both constraints)
- May add other more complex constraints

---

# Association rule extraction

- Brute-force approach
  - enumerate all possible permutations (i.e., association rules)
  - compute support and confidence for each rule
  - prune the rules that do not satisfy the minsup and minconf constraints
- Computationally unfeasible
- Given an itemset, the extraction process may be split
  - first generate frequent itemsets
  - next generate rules from each frequent itemset
- Example
  - Itemset: {Milk, Diapers} sup = 60%
  - Rules: Milk ⇒ Diapers (conf = 75%); Diapers ⇒ Milk (conf = 100%)

---

# Association rule extraction

**(1) Extraction of frequent itemsets**
- many different techniques
  - level-wise approaches (Apriori, …)
  - approaches without candidate generation (FP-growth, …)
  - other approaches
- most computationally expensive step
  - limit extraction time by means of support threshold

**(2) Extraction of association rules**
- generation of all possible binary partitioning of each frequent itemset
  - possibly enforcing a confidence threshold

---

# Frequent Itemset Generation

**Given d items, there are 2^d possible candidate itemsets**

```text
null
A  B  C  D  E
AB  AC  AD  AE  BC  BD  BE  CD  CE  DE
ABC  ABD  ABE  ACD  ACE  ADE  BCD  BCE  BDE  CDE
ABCD  ABCE  ABDE  ACDE  BCDE
ABCDE
```

*From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006*

---

# Frequent Itemset Generation

- Brute-force approach
  - each itemset in the lattice is a candidate frequent itemset
  - scan the database to count the support of each candidate
  - match each transaction against every candidate
- Complexity ~ O(|T| 2^d w)
  - |T| is number of transactions
  - d is number of items
  - w is transaction length

---

# Improving Efficiency

- Reduce the number of candidates
  - Prune the search space
    - complete set of candidates is 2^d
- Reduce the number of transactions
  - Prune transactions as the size of itemsets increases
    - reduce |T|
- Reduce the number of comparisons
  - Equal to |T| 2^d
  - Use efficient data structures to store the candidates or transactions

---

# The Apriori Principle

> "If an itemset is frequent, then all of its subsets must also be frequent"

- The support of an itemset can never exceed the support of any of its subsets
- It holds due to the **antimonotone property** of the support measure
  - Given two arbitrary itemsets A and B: if A ⊆ B then sup(A) ≥ sup(B)
- It reduces the number of candidates

---

# The Apriori Principle

AB is found to be infrequent → all its supersets are pruned (✂)

```text
null
A  B  C  D  E
AB ✗(infrequent)  AC  AD  AE  BC  BD  BE  CD  CE  DE
ABC ✂  ABD ✂  ABE ✂  ACD  ACE  ADE  BCD  BCE  BDE  CDE
ABCD ✂  ABCE ✂  ABDE ✂  ACDE  BCDE
ABCDE ✂
```

*From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006*

---

# Apriori Algorithm [Agr94]

- Level-based approach
  - at each iteration extracts itemsets of a given length k
- Two main steps for each level
  1. **Candidate generation**
     - *Join step*: generate candidates of length k+1 by joining frequent itemsets of length k
     - *Prune step*: apply Apriori principle: prune length k+1 candidate itemsets that contain at least one k-itemset that is not frequent
  2. **Frequent itemset generation**
     - scan DB to count support for k+1 candidates
     - prune candidates below minsup

---

# Apriori Algorithm [Agr94]

Pseudo-code

- C_k: candidate itemset of size k
- L_k: frequent itemset of size k

```text
L1 = {frequent items};
for (k = 1; Lk != ∅; k++) do
begin
    Ck+1 = candidates generated from Lk;
    for each transaction t in database do
        increment the count of all candidates in Ck+1
        that are contained in t
    Lk+1 = candidates in Ck+1 satisfying minsup
end
return ∪k Lk;
```

---

# Generating Candidates

- Sort L_k candidates in lexicographical order
- For each candidate of length k
  - Self-join with each candidate sharing same L_k-1 prefix
  - Prune candidates by applying Apriori principle
- Example: given L3 = {abc, abd, acd, ace, bcd}
  - Self-join
    - abcd from abc and abd
    - acde from acd and ace
  - Prune by applying Apriori principle
    - acde is removed because ade, cde are not in L3
  - **C4 = {abcd}**

---

# Apriori Algorithm: Example

| TID | Items |
|---|---|
| 1 | {A,B} |
| 2 | {B,C,D} |
| 3 | {A,C,D,E} |
| 4 | {A,D,E} |
| 5 | {A,B,C} |
| 6 | {A,B,C,D} |
| 7 | {B,C} |
| 8 | {A,B,C} |
| 9 | {A,B,D} |
| 10 | {B,C,E} |

*minsup > 1*

---

# Generate candidate 1-itemsets

**1st DB scan** → C1

| itemsets | sup |
|---|---|
| {A} | 7 |
| {B} | 8 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

*minsup > 1*

---

# Prune infrequent candidates in C1

- All itemsets in set C1 are frequent according to minsup > 1
- **L1 ≡ C1**

| itemsets | sup |
|---|---|
| {A} | 7 |
| {B} | 8 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

---

# Generate candidates from L1

L1 → **C2**

L1:

| itemsets | sup |
|---|---|
| {A} | 7 |
| {B} | 8 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

C2:

| itemsets |
|---|
| {A,B} |
| {A,C} |
| {A,D} |
| {A,E} |
| {B,C} |
| {B,D} |
| {B,E} |
| {C,D} |
| {C,E} |
| {D,E} |

---

# Count support for candidates in C2

**2nd DB scan**

| itemsets | sup |
|---|---|
| {A,B} | 5 |
| {A,C} | 4 |
| {A,D} | 4 |
| {A,E} | 2 |
| {B,C} | 6 |
| {B,D} | 3 |
| {B,E} | 1 |
| {C,D} | 3 |
| {C,E} | 2 |
| {D,E} | 2 |

---

# Prune infrequent candidates in C2

C2 (with support):

| itemsets | sup |
|---|---|
| {A,B} | 5 |
| {A,C} | 4 |
| {A,D} | 4 |
| {A,E} | 2 |
| {B,C} | 6 |
| {B,D} | 3 |
| {B,E} | 1 |
| {C,D} | 3 |
| {C,E} | 2 |
| {D,E} | 2 |

→ **L2** (infrequent {B,E} removed):

| itemsets | sup |
|---|---|
| {A,B} | 5 |
| {A,C} | 4 |
| {A,D} | 4 |
| {A,E} | 2 |
| {B,C} | 6 |
| {B,D} | 3 |
| {C,D} | 3 |
| {C,E} | 2 |
| {D,E} | 2 |

---

# Generate candidates from L2

L2:

| itemsets | sup |
|---|---|
| {A,B} | 5 |
| {A,C} | 4 |
| {A,D} | 4 |
| {A,E} | 2 |
| {B,C} | 6 |
| {B,D} | 3 |
| {C,D} | 3 |
| {C,E} | 2 |
| {D,E} | 2 |

→ **C3**:

| itemsets |
|---|
| {A,B,C} |
| {A,B,D} |
| {A,B,E} |
| {A,C,D} |
| {A,C,E} |
| {A,D,E} |
| {B,C,D} |
| {C,D,E} |

---

# Apply Apriori principle on C3

Prune {A,B,E}

- Its subset {B,E} is infrequent ({B,E} is not in L2)

C3 before pruning: {A,B,C}, {A,B,D}, {A,B,E}, {A,C,D}, {A,C,E}, {A,D,E}, {B,C,D}, {C,D,E}

C3 after pruning: {A,B,C}, {A,B,D}, {A,C,D}, {A,C,E}, {A,D,E}, {B,C,D}, {C,D,E}

---

# Count support for candidates in C3

**3rd DB scan**

| itemsets | sup |
|---|---|
| {A,B,C} | 3 |
| {A,B,D} | 2 |
| {A,C,D} | 2 |
| {A,C,E} | 1 |
| {A,D,E} | 2 |
| {B,C,D} | 2 |
| {C,D,E} | 1 |

---

# Prune infrequent candidates in C3

C3:

| itemsets | sup |
|---|---|
| {A,B,C} | 3 |
| {A,B,D} | 2 |
| {A,C,D} | 2 |
| {A,C,E} | 1 |
| {A,D,E} | 2 |
| {B,C,D} | 2 |
| {C,D,E} | 1 |

→ **L3**:

| itemsets | sup |
|---|---|
| {A,B,C} | 3 |
| {A,B,D} | 2 |
| {A,C,D} | 2 |
| {A,D,E} | 2 |
| {B,C,D} | 2 |

- {A,C,E} and {C,D,E} are actually infrequent
- They are discarded from C3

---

# Generate candidates from L3

L3:

| itemsets | sup |
|---|---|
| {A,B,C} | 3 |
| {A,B,D} | 2 |
| {A,C,D} | 2 |
| {A,D,E} | 2 |
| {B,C,D} | 2 |

→ **C4**:

| itemsets |
|---|
| {A,B,C,D} |

---

# Apply Apriori principle on C4

L3:

| itemsets | sup |
|---|---|
| {A,B,C} | 3 |
| {A,B,D} | 2 |
| {A,C,D} | 2 |
| {A,D,E} | 2 |
| {B,C,D} | 2 |

C4: {A,B,C,D}

- Check if {A,C,D} and {B,C,D} belong to L3
- L3 contains all 3-itemset subsets of {A,B,C,D}
- {A,B,C,D} is potentially frequent

---

# Count support for candidates in C4

**4th DB scan**

| itemsets | sup |
|---|---|
| {A,B,C,D} | 1 |

---

# Prune infrequent candidates in C4

C4:

| itemsets | sup |
|---|---|
| {A,B,C,D} | 1 |

- **L4 = ∅**
- {A,B,C,D} is actually infrequent
- {A,B,C,D} is discarded from C4

---

# Final set of frequent itemsets

| TID | Items |
|---|---|
| 1 | {A,B} |
| 2 | {B,C,D} |
| 3 | {A,C,D,E} |
| 4 | {A,D,E} |
| 5 | {A,B,C} |
| 6 | {A,B,C,D} |
| 7 | {B,C} |
| 8 | {A,B,C} |
| 9 | {A,B,D} |
| 10 | {B,C,E} |

*minsup > 1*

**L1**

| itemsets | sup |
|---|---|
| {A} | 7 |
| {B} | 8 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

**L2**

| itemsets | sup |
|---|---|
| {A,B} | 5 |
| {A,C} | 4 |
| {A,D} | 4 |
| {A,E} | 2 |
| {B,C} | 6 |
| {B,D} | 3 |
| {C,D} | 3 |
| {C,E} | 2 |
| {D,E} | 2 |

**L3**

| itemsets | sup |
|---|---|
| {A,B,C} | 3 |
| {A,B,D} | 2 |
| {A,C,D} | 2 |
| {A,D,E} | 2 |
| {B,C,D} | 2 |

---

# Counting Support of Candidates

- Scan transaction database to count support of each itemset
  - total number of candidates may be large
  - one transaction may contain many candidates
- Approach [Agr94]
  - candidate itemsets are stored in a **hash-tree**
    - leaf node of hash-tree contains a list of itemsets and counts
    - interior node contains a hash table
  - subset function finds all candidates contained in a transaction
    - match transaction subsets to candidates in hash tree

---

# Performance Issues in Apriori

- Candidate generation
  - Candidate sets may be huge
    - 2-itemset candidate generation is the most critical step
  - extracting long frequent itemsets requires generating all frequent subsets
- Multiple database scans
  - n + 1 scans when longest frequent pattern length is n

---

# Factors Affecting Performance

- **Minimum support threshold**
  - lower support threshold increases number of frequent itemsets
    - larger number of candidates
    - larger (max) length of frequent itemsets
- **Dimensionality (number of items) of the data set**
  - more space is needed to store support count of each item
  - if number of frequent items also increases, both computation and I/O costs may also increase
- **Size of database**
  - since Apriori makes multiple passes, run time of algorithm may increase with number of transactions
- **Average transaction width**
  - transaction width increases in dense data sets
  - may increase max length of frequent itemsets and traversals of hash tree
    - number of subsets in a transaction increases with its width

---

# Improving Apriori Efficiency

- **Hash-based itemset counting** [Yu95]
  - A k-itemset whose corresponding hashing bucket count is below the threshold cannot be frequent
- **Transaction reduction** [Yu95]
  - A transaction that does not contain any frequent k-itemset is useless in subsequent scans
- **Partitioning** [Sav96]
  - Any itemset that is potentially frequent in DB must be frequent in at least one of the partitions of DB

---

# Improving Apriori Efficiency

- **Sampling** [Toi96]
  - mining on a subset of given data, lower support threshold + a method to determine the completeness
- **Dynamic Itemset Counting** [Motw98]
  - add new candidate itemsets only when all of their subsets are estimated to be frequent

---

# FP-growth Algorithm [Han00]

- Exploits a main memory compressed representation of the database, the **FP-tree**
  - high compression for dense data distributions
    - less so for sparse data distributions
  - complete representation for frequent pattern mining
  - enforces support constraint
- Frequent pattern mining by means of FP-growth
  - recursive visit of FP-tree
  - applies divide-and-conquer approach
    - decomposes mining task into smaller subtasks
- Only two database scans
  - count item supports + build FP-tree

---

# FP-tree construction

| TID | Items |
|---|---|
| 1 | {A,B} |
| 2 | {B,C,D} |
| 3 | {A,C,D,E} |
| 4 | {A,D,E} |
| 5 | {A,B,C} |
| 6 | {A,B,C,D} |
| 7 | {B,C} |
| 8 | {A,B,C} |
| 9 | {A,B,D} |
| 10 | {B,C,E} |

*minsup > 1*

1. Count item support and prune items below minsup threshold
2. Build **Header Table** by sorting items in decreasing support order

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

---

# FP-tree construction

| TID | Items |
|---|---|
| 1 | {A,B} |
| 2 | {B,C,D} |
| 3 | {A,C,D,E} |
| 4 | {A,D,E} |
| 5 | {A,B,C} |
| 6 | {A,B,C,D} |
| 7 | {B,C} |
| 8 | {A,B,C} |
| 9 | {A,B,D} |
| 10 | {B,C,E} |

*minsup > 1*

1. Count item support and prune items below minsup threshold
2. Build Header Table by sorting items in decreasing support order
3. Create FP-tree
   - For each transaction t in DB
     - order transaction t items in decreasing support order (same order as Header Table)
     - insert transaction t in FP-tree
       - use existing path for common prefix
       - create new branch when path becomes different

---

# FP-tree construction

**Transaction** TID 1: {A,B}  →  **Sorted transaction**: {B,A}

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
└── B:1
    └── A:1
```

---

# FP-tree construction

**Transaction** TID 2: {B,C,D}  →  **Sorted transaction**: {B,C,D}

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
└── B:2
    ├── A:1
    └── C:1
        └── D:1
```

---

# FP-tree construction

**Transaction** TID 3: {A,C,D,E}  →  **Sorted transaction**: {A,C,D,E}

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
├── B:2
│   ├── A:1
│   └── C:1
│       └── D:1
└── A:1
    └── C:1
        └── D:1
            └── E:1
```

---

# FP-tree construction

**Transaction** TID 4: {A,D,E}  →  **Sorted transaction**: {A,D,E}

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
├── B:2
│   ├── A:1
│   └── C:1
│       └── D:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

---

# FP-tree construction

**Transaction** TID 5: {A,B,C}  →  **Sorted transaction**: {B,A,C}

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
├── B:3
│   ├── A:2
│   │   └── C:1
│   └── C:1
│       └── D:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

---

# FP-tree construction

**Transaction** TID 6: {A,B,C,D}  →  **Sorted transaction**: {B,A,C,D}

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
├── B:4
│   ├── A:3
│   │   └── C:2
│   │       └── D:1
│   └── C:1
│       └── D:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

---

# FP-tree construction

**Transaction** TID 7: {B,C}  →  **Sorted transaction**: {B,C}

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
├── B:5
│   ├── A:3
│   │   └── C:2
│   │       └── D:1
│   └── C:2
│       └── D:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

---

# FP-tree construction

**Transaction** TID 8: {A,B,C}  →  **Sorted transaction**: {B,A,C}

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
├── B:6
│   ├── A:4
│   │   └── C:3
│   │       └── D:1
│   └── C:2
│       └── D:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

---

# FP-tree construction

**Transaction** TID 9: {A,B,D}  →  **Sorted transaction**: {B,A,D}

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
├── B:7
│   ├── A:5
│   │   ├── C:3
│   │   │   └── D:1
│   │   └── D:1
│   └── C:2
│       └── D:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

---

# FP-tree construction

**Transaction** TID 10: {B,C,E}  →  **Sorted transaction**: {B,C,E}

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
├── B:8
│   ├── A:5
│   │   ├── C:3
│   │   │   └── D:1
│   │   └── D:1
│   └── C:3
│       ├── D:1
│       └── E:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

---

# Final FP-tree

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
├── B:8
│   ├── A:5
│   │   ├── C:3
│   │   │   └── D:1
│   │   └── D:1
│   └── C:3
│       ├── D:1
│       └── E:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

*Item pointers are used to assist frequent itemset generation*

---

# FP-growth Algorithm

- Scan Header Table from lowest support item up
- For each item i in Header Table extract frequent itemsets including item i and items preceding it in Header Table
  1. build **Conditional Pattern Base** for item i (*i-CPB*)
     - Select prefix-paths of item i from FP-tree
  2. recursive invocation of FP-growth on i-CPB

---

# Example

- Consider item **D** and extract frequent itemsets including D and supported combinations of items A, B, C

Header Table

| Item | sup |
|---|---|
| {B} | 8 |
| {A} | 7 |
| {C} | 7 |
| {D} | 5 |
| {E} | 3 |

FP-tree

```text
{}
├── B:8
│   ├── A:5
│   │   ├── C:3
│   │   │   └── D:1
│   │   └── D:1
│   └── C:3
│       ├── D:1
│       └── E:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

---

# Conditional Pattern Base of D

- (1) Build D-CPB
  - Select prefix-paths of item D from FP-tree

**Frequent itemset: D, sup(D) = 5**

```text
{}
├── B:8
│   ├── A:5
│   │   ├── C:3
│   │   │   └── D:1
│   │   └── D:1
│   └── C:3
│       ├── D:1
│       └── E:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

---

# Conditional Pattern Base of D

FP-tree:

```text
{}
├── B:8
│   ├── A:5
│   │   ├── C:3
│   │   │   └── D:1
│   │   └── D:1
│   └── C:3
│       ├── D:1
│       └── E:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

D-CPB

| Items | sup |
|---|---|
| {B,A,C} | 1 |

---

# Conditional Pattern Base of D

FP-tree:

```text
{}
├── B:8
│   ├── A:5
│   │   ├── C:3
│   │   │   └── D:1
│   │   └── D:1
│   └── C:3
│       ├── D:1
│       └── E:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

D-CPB

| Items | sup |
|---|---|
| {B,A,C} | 1 |
| {B,A} | 1 |

---

# Conditional Pattern Base of D

FP-tree:

```text
{}
├── B:8
│   ├── A:5
│   │   ├── C:3
│   │   │   └── D:1
│   │   └── D:1
│   └── C:3
│       ├── D:1
│       └── E:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

D-CPB

| Items | sup |
|---|---|
| {B,A,C} | 1 |
| {B,A} | 1 |
| {B,C} | 1 |

---

# Conditional Pattern Base of D

FP-tree:

```text
{}
├── B:8
│   ├── A:5
│   │   ├── C:3
│   │   │   └── D:1
│   │   └── D:1
│   └── C:3
│       ├── D:1
│       └── E:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

D-CPB

| Items | sup |
|---|---|
| {B,A,C} | 1 |
| {B,A} | 1 |
| {B,C} | 1 |
| {A,C} | 1 |

---

# Conditional Pattern Base of D

FP-tree:

```text
{}
├── B:8
│   ├── A:5
│   │   ├── C:3
│   │   │   └── D:1
│   │   └── D:1
│   └── C:3
│       ├── D:1
│       └── E:1
└── A:2
    ├── C:1
    │   └── D:1
    │       └── E:1
    └── D:1
        └── E:1
```

D-CPB

| Items | sup |
|---|---|
| {B,A,C} | 1 |
| {B,A} | 1 |
| {B,C} | 1 |
| {A,C} | 1 |
| {A} | 1 |

---

# Conditional Pattern Base of D

- (1) Build D-CPB
  - Select prefix-paths of item D from FP-tree

D-CPB

| Items | sup |
|---|---|
| {B,A,C} | 1 |
| {B,A} | 1 |
| {B,C} | 1 |
| {A,C} | 1 |
| {A} | 1 |

D-conditional Header Table

| Item | sup |
|---|---|
| {A} | 4 |
| {B} | 3 |
| {C} | 3 |

D-conditional FP-tree

```text
{}
├── A:4
│   ├── B:2
│   │   └── C:1
│   └── C:1
└── B:1
    └── C:1
```

- (2) Recursive invocation of FP-growth on D-CPB

---

# Conditional Pattern Base of DC

- (1) Build DC-CPB
  - Select prefix-paths of item C from D-conditional FP-tree

**Frequent itemset: DC, sup(DC) = 3**

D-conditional FP-tree

```text
{}
├── A:4
│   ├── B:2
│   │   └── C:1
│   └── C:1
└── B:1
    └── C:1
```

DC-CPB

| Items | sup |
|---|---|
| {A,B} | 1 |
| {A} | 1 |
| {B} | 1 |

---

# Conditional Pattern Base of DC

- (1) Build DC-CPB
  - Select prefix-paths of item C from D-conditional FP-tree

DC-CPB

| Items | sup |
|---|---|
| {A,B} | 1 |
| {A} | 1 |
| {B} | 1 |

DC-conditional Header Table

| Item | sup |
|---|---|
| {A} | 2 |
| {B} | 2 |

DC-conditional FP-tree

```text
{}
├── A:2
│   └── B:1
└── B:1
```

- (2) Recursive invocation of FP-growth on DC-CPB

---

# Conditional Pattern Base of DCB

- (1) Build DCB-CPB
  - Select prefix-paths of item B from DC-conditional FP-tree

**Frequent itemset: DCB, sup(DCB) = 2**

DC-conditional FP-tree

```text
{}
├── A:2
│   └── B:1
└── B:1
```

DCB-CPB

| Items | sup |
|---|---|
| {A} | 1 |

---

# Conditional Pattern Base of DCB

- (1) Build DCB-CPB
  - Select prefix-paths of item B from DC-conditional FP-tree

DCB-CPB

| Items | sup |
|---|---|
| {A} | 1 |

- Item A is infrequent in DCB-CPB
  - A is removed from DCB-CPB
  - DCB-CPB is empty
- (2) The search backtracks to DC-CPB

---

# Conditional Pattern Base of DCA

- (1) Build DCA-CPB
  - Select prefix-paths of item A from DC-conditional FP-tree

**Frequent itemset: DCA, sup(DCA) = 2**

DC-conditional FP-tree

```text
{}
├── A:2
│   └── B:1
└── B:1
```

- DCA-CPB is empty (no transactions)
- (2) The search backtracks to D-CPB

---

# Conditional Pattern Base of DB

- (1) Build DB-CPB
  - Select prefix-paths of item B from D-conditional FP-tree

**Frequent itemset: DB, sup(DB) = 3**

D-conditional FP-tree

```text
{}
├── A:4
│   ├── B:2
│   │   └── C:1
│   └── C:1
└── B:1
    └── C:1
```

DB-CPB

| Items | sup |
|---|---|
| {A} | 2 |

---

# Conditional Pattern Base of DB

- (1) Build DB-CPB
  - Select prefix-paths of item B from D-conditional FP-tree

DB-CPB

| Items | sup |
|---|---|
| {A} | 2 |

DB-conditional Header Table

| Items | sup |
|---|---|
| {A} | 2 |

DB-conditional FP-tree

```text
{}
└── A:2
```

- (2) Recursive invocation of FP-growth on DB-CPB

---

# Conditional Pattern Base of DBA

- (1) Build DBA-CPB
  - Select prefix-paths of item A from DB-conditional FP-tree

**Frequent itemset: DBA, sup(DBA) = 2**

DB-conditional FP-tree

```text
{}
└── A:2
```

- DBA-CPB is empty (no transactions)
- (2) The search backtracks to D-CPB

---

# Conditional Pattern Base of DA

- (1) Build DA-CPB
  - Select prefix-paths of item A from D-conditional FP-tree

**Frequent itemset: DA, sup(DA) = 4**

D-conditional FP-tree

```text
{}
├── A:4
│   ├── B:2
│   │   └── C:1
│   └── C:1
└── B:1
    └── C:1
```

- DA-CPB is empty (no transactions)
- **The search ends**

---

# Frequent itemsets with prefix D

- Frequent itemsets including D and supported combinations of items B, A, C

| itemsets | sup |
|---|---|
| {D} | 5 |
| {A,D} | 4 |
| {B,D} | 3 |
| {C,D} | 3 |
| {A,B,D} | 2 |
| {A,C,D} | 2 |
| {B,C,D} | 2 |

*minsup > 1*

---

# Other approaches

- Many other approaches to frequent itemset extraction
- May exploit a different database representation
  - represent the **tidset** of each item [Zak00]

**Horizontal data layout**

| TID | Items |
|---|---|
| 1 | A,B,E |
| 2 | B,C,D |
| 3 | C,E |
| 4 | A,C,D |
| 5 | A,B,C,D |
| 6 | A,E |
| 7 | A,B |
| 8 | A,B,C |
| 9 | A,C,D |
| 10 | B |

**Vertical data layout**

| Item | TID list |
|---|---|
| A | 1 4 5 6 7 8 9 |
| B | 1 2 5 7 8 10 |
| C | 2 3 4 5 8 9 |
| D | 2 4 5 9 |
| E | 1 3 6 |

*From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006*

---

# Compact Representations

- Some itemsets are redundant because they have identical support as their supersets

Transaction table with 30 binary items (A1–A10, B1–B10, C1–C10), 15 transactions:

| TID | A1…A10 | B1…B10 | C1…C10 |
|---|---|---|---|
| 1–5 | all 1 | all 0 | all 0 |
| 6–10 | all 0 | all 1 | all 0 |
| 11–15 | all 0 | all 0 | all 1 |

- Number of frequent itemsets $= 3 \times \sum_{k=1}^{10} \binom{10}{k}$
- A compact representation is needed

*From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006*

---

# Maximal Frequent Itemset

An itemset is **frequent maximal** if none of its immediate supersets is frequent

*(Original figure: lattice over {A,B,C,D,E} with a border separating frequent from infrequent itemsets; the maximal itemsets are the frequent ones lying just below the border, e.g. ABCD, while E-containing supersets are infrequent.)*

```text
null
A  B  C  D  E
AB  AC  AD  AE  BC  BD  BE  CD  CE  DE
ABC  ABD  ABE  ACD  ACE  ADE  BCD  BCE  BDE  CDE
ABCD  ABCE  ABDE  ACDE  BCDE
ABCDE
```

*From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006*

---

# Closed Itemset

An itemset is **closed** if none of its immediate supersets has the same support as the itemset

| TID | Items |
|---|---|
| 1 | {A,B} |
| 2 | {B,C,D} |
| 3 | {A,B,C,D} |
| 4 | {A,B,D} |
| 5 | {A,B,C,D} |

| itemset | sup |
|---|---|
| {A} | 4 |
| {B} | 5 |
| {C} | 3 |
| {D} | 4 |
| {A,B} | 4 |
| {A,C} | 2 |
| {A,D} | 3 |
| {B,C} | 3 |
| {B,D} | 4 |
| {C,D} | 3 |

| itemset | sup |
|---|---|
| {A,B,C} | 2 |
| {A,B,D} | 3 |
| {A,C,D} | 2 |
| {B,C,D} | 3 |
| {A,B,C,D} | 2 |

*From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006*

---

# Maximal vs Closed Itemsets

Transaction database:

| TID | Items |
|---|---|
| 1 | ABC |
| 2 | ABCD |
| 3 | BCE |
| 4 | ACDE |
| 5 | DE |

Lattice annotated with **transaction ids** (itemsets with no TIDs are not supported by any transaction, e.g. ABCDE):

```text
null
A [1,2,4]  B [1,2,3]  C [1,2,3,4]  D [2,4,5]  E [3,4,5]
AB [1,2]  AC [1,2,4]  AD [2,4]  AE [4]  BC [1,2,3]  BD [2]  BE [3]  CD [2,4]  CE [3,4]  DE [4,5]
ABC [1,2]  ABD [2]  ABE  ACD [2,4]  ACE [4]  ADE [4]  BCD [2]  BCE [3]  BDE  CDE [4]
ABCD [2]  ABCE  ABDE  ACDE [4]  BCDE
ABCDE
```

*From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006*

---

# Maximal vs Closed Frequent Itemsets

**Minimum support = 2**

```text
null
A(3)  B(3)  C(4) <closed>  D(3) <closed>  E(3) <closed>
AB(2)  AC(3) <closed>  AD(2)  AE  BC(3) <closed>  BD  BE  CD(2)  CE(2) <closed+maximal>  DE(2) <closed+maximal>
ABC(2) <closed+maximal>  ABD  ABE  ACD(2) <closed+maximal>  ACE  ADE  BCD  BCE  BDE  CDE
ABCD  ABCE  ABDE  ACDE  BCDE
ABCDE
```

- Closed but not maximal / closed and maximal are tagged above; (n) = support count
- **# Closed = 9**
- **# Maximal = 4**

*From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006*

---

# Maximal vs Closed Itemsets

Nested sets (from the outermost to the innermost):

```text
┌───────────────────────────────┐
│ Frequent Itemsets             │
│  ┌─────────────────────────┐  │
│  │ Closed Frequent Itemsets│  │
│  │  ┌───────────────────┐  │  │
│  │  │ Maximal Frequent  │  │  │
│  │  │ Itemsets          │  │  │
│  │  └───────────────────┘  │  │
│  └─────────────────────────┘  │
└───────────────────────────────┘
```

*From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006*

---

# Effect of Support Threshold

- Selection of the appropriate minsup threshold is not obvious
- If minsup is **too high**
  - itemsets including rare but interesting items may be lost
    - example: pieces of jewellery (or other expensive products)
- If minsup is **too low**
  - it may become computationally very expensive
  - the number of frequent itemsets becomes very large

---

# Interestingness Measures

- A large number of pattern may be extracted
  - rank patterns by their interestingness
- **Objective measures**
  - rank patterns based on statistics computed from data
  - initial framework [Agr94] only considered support and confidence
  - other statistical measures available
- **Subjective measures**
  - rank patterns according to user interpretation [Silb98]
    - interesting if it contradicts the expectation of a user
    - interesting if it is actionable

---

# Confidence measure: always reliable?

- 5000 high school students are given
  - 3750 eat cereals
  - 3000 play basket
  - 2000 eat cereals and play basket
- Rule **play basket ⇒ eat cereals**: sup = 40%, conf = 66,7%
  - is misleading because *eat cereals* has sup 75% (> 66,7%)
- Problem caused by high frequency of rule head
  - negative correlation

|  | basket | not basket | total |
|---|---|---|---|
| cereals | 2000 | 1750 | 3750 |
| not cereals | 1000 | 250 | 1250 |
| total | 3000 | 2000 | 5000 |

---

# Correlation or lift

$$r: A \Rightarrow B$$

$$\text{Correlation} = \frac{P(A,B)}{P(A)\,P(B)} = \frac{conf(r)}{sup(B)}$$

- **Statistical independence**
  - Correlation = 1
- **Positive correlation**
  - Correlation > 1
- **Negative correlation**
  - Correlation < 1

---

# Example

- Association rule **play basket ⇒ eat cereals** has corr = 0.89
  - negative correlation
- but rule **play basket ⇒ not (eat cereals)** has corr = 1,34

---

![bg contain](img/interestingness-measures.png)

<!-- Slide 86 of the original is a picture: table of 21 objective interestingness measures (φ-coefficient, Goodman-Kruskal's λ, odds ratio, Yule's Q and Y, Kappa, mutual information, J-measure, Gini index, support, confidence, Laplace, conviction, interest, cosine, Piatetsky-Shapiro's, certainty factor, added value, collective strength, Jaccard, Klosgen) with their formulas. -->

---

# Considering weight

- Items may be characterized by different importance within a transaction
  - Example: product quantity or price in transactions
- Transactions may be weighted
  - Example: discount on entire market basket
- **Weighted dataset**
  - Each item is assigned a weight measuring its relevance in the corresponding transaction

---

# Weighted association rules

- Consider item/transaction weights during association rule extraction
- Extend rule quality measures
  - E.g., weighted support, weighted confidence
- Apply ad-hoc weight aggregation functions
  - E.g., min, max, avg

---

# Considering hierarchies

- Generalization hierarchies
  - Aggregation over attributes in a dataset
  - Typically user provided
- Examples
  - Time hierarchy
  - Product category
  - Location hierarchy
  - …

---

# Taxonomy

- A **taxonomy** is a set of *is-a* hierarchies that aggregate data items into higher-level concepts
- **Data item**
  - Instance in the (transactional) dataset
  - Represents detailed concepts
- **Generalized item**
  - Aggregation in higher-level concepts
  - Represents abstractions on instances

---

# Generalized itemsets

- Sets of items at different generalization levels
  - May contain data items together with generalized items defined in the taxonomy
  - Summarize knowledge represented by a set of lower-level descendants
  - Both frequent and infrequent
- A generalized itemset **covers** a transaction when
  - all its generalized items are ancestors of items included in the transaction
  - its data items are included in the transaction
- **Generalized itemset support**
  - ratio between number of covered transactions and dataset cardinality

---

# Context-aware data analysis

- Context data provided by different, possibly heterogeneous, sources
- Mobile devices provide information on
  - the user context (e.g., GPS coordinates)
  - the supplied services
    - temporal information
    - service description
    - duration
- Additional information available
  - demographics of the user requesting the service

---

# Generalized itemset example

`user: John, time: 6.05 p.m., service: Weather` **(s = 0.005%)**

- A very low support
  - The itemset may be discarded
- By generalizing
  - the time attribute on a time period
  - the user on a user category

`user: employee, time: 6 p.m. to 7 p.m., service: Weather` **(s = 0.2%)**

- May discover interesting properties generalizing infrequent items

---

# Generalized association rules

- Extension of "classical" association rules **X → Y**
  - X and Y are either generalized or not generalized itemsets
- Extract associations among data items at multiple abstraction levels
- Support, confidence and lift are defined accordingly

---

# Patient data analysis

- Analysis of multiple level correlations on patient treatment historical data
  - Dataset collected by an Italian Local Health Center
    - Diabetes complications at various severity levels
    - 95K records, 3.5K patients
  - Features
    - Prescribed examinations (26 examinations, 7 categories)
    - Prescribed drugs (200 drugs, 14 categories)
    - Census patient data (gender, age discretized in age groups)
- Sparse dataset
  - Difficult setting of support threshold
    - Low: generates too many rules
    - High: interesting information at lower levels of abstraction may remain hidden

---

# High level rules

- Only generalized itemsets
  - Represent general knowledge
  - May be too high level to perform targeted analyses
- Example: **(Examination, Liver) → (Examination, Kidney)**
  - Frequently prescribed together
  - May be used for examination scheduling

---

# Cross level rules

- Different abstraction levels (generalized items and data items)
  - Combine detailed and general information
- Example: **(Examination, Liver) → (Examination, Uric acid)**
  - Insight into specific kidney examinations correlated with liver examinations
  - Confidence: 74.8%

---

# Low-level rules

- Only not generalized itemsets (only data items)
  - Very detailed knowledge
- Large rule set
  - Covered by high and cross-level rules
  - Challenging exploration task
- Drill down exploration based on formerly extracted high and cross-level rules
