---
marp: true
theme: default
paginate: true
size: 4:3
style: |
  section { font-size: 28px; }
  section h1 { border-bottom: 2px solid #000; padding-bottom: 8px; }
  section.title { justify-content: flex-end; }
  section.title h1 { font-size: 56px; border-bottom: none; }
  section.divider { justify-content: flex-start; }
  section.divider h1 { font-size: 56px; }
  strong { color: #00AEEF; }
  pre { font-size: 0.65em; }
  blockquote { background: #FFF2CC; border-left: 6px solid #00AEEF; color: #00AEEF; padding: 8px 16px; }
---

<!-- _class: title -->
<!-- _paginate: false -->

Part II

# MapReduce patterns

---

<!-- _class: divider -->

# Data Organization Patterns

---

# Data Organization Patterns

- Are used to reorganize/split in subsets the input data
  - Binning (not covered in these slides)
  - Shuffling
- The output of an application based on an organization pattern is usually the input of another application(s)

---

<!-- _class: divider -->

# Data Organization Patterns

## Shuffling

---

# Shuffling

- Goal
  - Randomize the order of the data (records)
- Motivation
  - Randomize the order of the data
    - For anonymization reasons
    - For selecting a subset of random data (records)

---

# Shuffling - structure

- Mappers
  - Emit one (key, value) for each input record
    - key is a random key (i.e., a random number)
    - value is the input record
- Reducers
  - Emit one (key, value) pair for each value in [list-of-values] of the input (key, [list-of-values]) pair

---

# Shuffling - structure

```text
(offset, input record1)           (random key, input record1)
(offset, input record2)  ──▶ [Mapper] ──(random key, input record2)──┐
....                                      ......                     │
                                                                     ├─▶ [Reducer] ──▶ (input record_j, null)
(offset, input record_i)                                             │                 (input record_2, null)
(offset, input record_k) ──▶ [Mapper] ──────────────────────────────┤                 ....
....                                                                 │
                                                                     ├─▶ [Reducer] ──▶ (input record_1, null)
....                                                                 │                 (input record_k, null)
....                     ──▶ [Mapper] ──────────────────────────────┘                 ....
....
```

---

<!-- _class: divider -->

# Metapatterns

---

# Metapatterns

- Are used to organize the workflow of a complex application executing many jobs
  - Job Chaining

---

<!-- _class: divider -->

# Metapatterns

## Job Chaining

---

# Job Chaining

- Goal
  - Execute a sequence of jobs (synchronizing them)
- Intent
  - Manage the workflow of complex applications based on many phases (iterations)
    - Each phase is associated with a different MapReduce Job (i.e., one sub-application)
    - The output of a phase is the input of the next one
- Motivation
  - Real application are usually based on many phases

---

# Job Chaining - structure

- The (single) Driver
  - Contains the workflow of the application
  - Executes the jobs in the proper order
- Mappers, reducers, and combiners
  - Each phase of the complex application is implement by a MapReduce Job
    - i.e., it is associated with a mapper, a reducer (and a combiner if it is useful)

---

# Job Chaining - structure

```text
[Input data set] ──▶ [ Job1 ] ──▶ [Output Job1]
                                        │
                                        ▼
                                   [ Job2 ] ──▶ [Output Job2]
                                                     │
                                                     ▼
                                                [ Jobn ] ──▶ [Final output]
```

---

# Complex workflow

- More complex workflows, which execute jobs in parallel, can also be implemented
- However, the synchronization of the jobs become more complex

---

<!-- _class: divider -->

# Join Patterns

---

# Join Patterns

- Are use to implement the join operators of the relational algebra (i.e., the join operators of traditional relational databases)
  - Reduce side join
  - Map side join

---

# Join Patterns

- We will focus on the natural join
- However, the pattern is analogous for the other types of joins (theta-, semi-, outer-join)

---

<!-- _class: divider -->

# Join Patterns

## Reduce side natural join

---

# Reduce side natural join

- Goal
  - Join the content of two relations (i.e., relational tables)
    - Both tables are large
- Motivation
  - The join operation is useful in many applications

---

# Reduce side natural join - structure

- There are two mapper classes
  - One mapper class for each table
- Mappers
  - Emit one (key, value) pair for each input record
    - Key is the value of the common attribute(s)
    - Value is the concatenation of the name of the table of the current record and the content of the current record

---

# Reduce side natural join - structure

- Suppose you want to join the following tables
  - ***Users*** with schema userid, name, surname
  - ***Likes*** with schema userid, movieGenre
- The record
  - userid=u1, name=Paolo, surname=Garza of the Users table will generate the pair
    - (userid=u1, “Users:name=Paolo,surname=Garza”)
- While the record
  - userid=u1, movieGenre=horror of the Likes table will generate the pair
    - (userid=u1, “Likes:movieGenre=horror”)

---

# Reduce side natural join - structure

- Reducers
  - Iterate over the values associated with each key (value of the common attributes) and compute the “local natural join” for the current key
    - Generate a copy for each pair of values such that one record is a record of the first table and the other is the record of the other table

---

# Reduce side natural join - structure

- For instance, the (key, [list of values]) pair
  - (userid=u1,[“User:name=Paolo,surname=Garza”, “Likes:movieGenre=horror”, “Likes:movieGenre=adventure”] will generate the following output (key,value) pairs
    - (userid=u1,“name=Paolo,surname=Garza,genre=horror”)
    - (userid=u1,“name=Paolo,surname=Garza, genre=adventure”)

---

# Reduce side natural join - structure

```text
Relation A (Table A)                 (common attributes, table name + record)
(offset, recordA1) ──▶ [Mapper A]    (common attributes, table name + record)
(offset, recordA2)       ....        ......
(offset, recordA3)                              ┌─▶ [Reducer] ──▶ (null, A_i join B_j)
....               ──▶ [Mapper A] ──────────────┤                 (null, A_k join B_l)
                                                │                 ....
Relation B (Table B)                            │
(offset, recordB1) ──▶ [Mapper B] ──────────────┤
(offset, recordB2)       ....                   └─▶ [Reducer] ──▶ (null, A_i join B_j)
....               ──▶ [Mapper B] ──────────────                  (null, A_k join B_l)
                                                                  ....
(every mapper sends its pairs to every reducer, according to the key)
```

---

<!-- _class: divider -->

# Join Patterns

## Map side natural join

---

# Map side natural join

- Goal
  - Join the content of two relations (i.e., relational tables)
    - One table is large
    - The other is small enough to be completely loaded in main memory
- Motivation
  - The join operation is useful in many applications and frequently one of the two tables is small

---

# Map side natural join - structure

- Map-only job
- Mapper class
  - Processes the content of the large table
    - Receives one input (key,value) pair for each record of the large table and joins it with the “small” table
- The distributed cache approach is used to “provide” a copy of the small table to all mappers

---

# Map side natural join - structure

- Each mapper
  - Performs the “local natural join” between the current record (of the large table) it is processing and the records of the small table (that is in the distributed cache)
    - The content of the small table (file) is loaded in the main memory of each mapper during the execution of its setup method

---

# Map side natural join - structure

```text
Relation A (Table A)
(offset, recordA1) ──▶ [Mapper A] ──▶ (null, A_i join B_j)
(offset, recordA2)         ▲          (null, A_k join B_l)
(offset, recordA3)         │          ....
....                       │
                           │ Distributed cache
                           │
(offset, recordA...) ──▶ [Mapper A] ──▶ (null, A_i join B_j)
                           ▲            (null, A_k join B_l)
                           │            ....
Relation B (Table B)       │
(offset, recordB1) ────────┘  (Distributed cache)
(offset, recordB2)
....
```

---

<!-- _class: divider -->

# Join Patterns

## Theta-join, Semi-join, Outer-join

---

# Theta-join, Semi-join, Outer-join

- The SQL language is characterized by many types of joins
  - Theta-join
  - Semi-join
  - Outer-join
- The same patterns used for implementing the natural join can be used also for the other SQL joins
  - The “local join” in the reducer of the reduce side natural join (in the mapper of the map side natural join) is substituted with the type of join of interest (theta-, semi-, or outer-join)
