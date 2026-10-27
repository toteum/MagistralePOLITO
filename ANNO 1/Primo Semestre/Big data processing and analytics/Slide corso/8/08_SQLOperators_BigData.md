---
marp: true
theme: default
paginate: true
size: 4:3
style: |
  section {
    font-family: 'Segoe UI', Calibri, Arial, sans-serif;
    font-size: 30px;
    padding: 50px 60px;
  }
  section h1 {
    font-size: 1.5em;
    font-weight: 700;
    border-bottom: 3px solid #000;
    padding-bottom: 0.25em;
    margin-bottom: 0.6em;
  }
  section.title {
    justify-content: flex-end;
  }
  section.title h1 {
    font-size: 1.9em;
    border-bottom: 2px solid #999;
    padding-bottom: 0.5em;
  }
  ul > li::marker { color: #f0ad00; }
  ul ul > li::marker { color: #5bb4cf; }
  ul ul ul > li::marker { color: #e8788a; }
  table {
    font-size: 0.6em;
    border-collapse: collapse;
    margin: 0.3em 0;
  }
  th {
    background: #f0ad00;
    color: #2a6f8a;
    border: 2px solid #000;
    padding: 4px 10px;
  }
  td {
    color: #2a6f8a;
    border: 1px solid #000;
    padding: 4px 10px;
  }
  em { color: #c0392b; }
  h3 { color: #2a6f8a; font-weight: 400; margin: 0.2em 0; }
  section.small { font-size: 26px; }
---

<!-- _class: title -->
<!-- _paginate: false -->

# Relational Algebra Operations and MapReduce

---

# Relational Algebra Operators

- The relational algebra and the SQL language have many useful operators
  - Selection
  - Projection
  - Union, intersection, and difference
  - Join (see Join design patterns)
  - Aggregations and Group by (see the Summarization design patterns)

---

# Relational Algebra Operators

- The MapReduce paradigm can be used to implement relational operators
  - However, the MapReduce implementation is efficient only when a full scan of the input table(s) is needed
    - i.e., when queries are not selective and process all data
  - Selective queries, which return few tuples/records of the input tables, are usually not efficient when implemented by using a MapReduce approach

---

# Relational Algebra Operators

- Most preprocessing activities involve relational operators
  - E.g., ETL processes in the data warehousing application context

---

# Relations/Tables

- Relations/Tables (also the big ones) can be stored in the HDFS distributed file system
  - They are broken in blocks and spread across the servers of the Hadoop cluster

---

# Relations/Tables

- Note
  - In relational algebra, relations/tables do not contain duplicate records by definition
  - This constraint must be satisfied by both the input and the output relations/tables

---

# Selection

- σ<sub>C</sub> (R)
  - Applies predicate (condition) C to each record of table R
  - Produces a relation containing only the records that satisfy predicate C
- The selection operator can be implemented by using the filtering pattern

---

# Selection

### Courses

| CCode | CName | Semester | ProfID |
|---|---|---|---|
| M2170 | Computer science | 1 | D102 |
| M4880 | Digital systems | 2 | D104 |
| F1401 | Electronics | 1 | D104 |
| F0410 | Databases | 2 | D102 |

- Find the courses held in the second semester
- σ<sub>Semester=2</sub> (Courses)

---

# Selection

### Courses

| CCode | CName | Semester | ProfID |
|---|---|---|---|
| M2170 | Computer science | 1 | D102 |
| *M4880* | *Digital systems* | *2* | *D104* |
| F1401 | Electronics | 1 | D104 |
| *F0410* | *Databases* | *2* | *D102* |

⬇

### Result

| CCode | CName | Semester | ProfID |
|---|---|---|---|
| M4880 | Digital systems | 2 | D104 |
| F0410 | Databases | 2 | D102 |

---

# Selection

- Map-only job
- Each mapper
  - Analyzes one record at a time of its split
    - If the record satisfies C then it emits a (key,value) pair with key=record and value=null
    - Otherwise, it discards the record

---

# Projection

- π<sub>S</sub>(R)
  - For each record of table R, keeps only the attributes in S
  - Produces a relation with a schema equal to S (i.e., a relation containing only the attributes in S)
  - Removes duplicates, if any

---

# Projection

### Professors

| ProfId | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D105 | Jones | Computer engineering |
| D104 | Smith | Electronics |

- Find the surnames of all professors
- π<sub>PSurname</sub>(Professors)

---

# Projection

### Professors

| ProfId | *PSurname* | Department |
|---|---|---|
| D102 | *Smith* | Computer engineering |
| D105 | *Jones* | Computer engineering |
| D104 | *Smith* | Electronics |

⬇

### Result

| PSurname |
|---|
| Smith |
| Jones |

- Duplicated values are removed

---

# Projection

- Each mapper
  - Analyzes one record at a time of its split
    - For each record r in R
      - It selects the values of the attributes in S and constructs a new record r’
      - It emits a (key,value) pair with key=r’ and value=null
- Each reducer
  - Emits one (key, value) pair for each input (key, [list of values]) pair with key=r’ and value=null

---

# Union

- R ∪ S
  - R and S have the same schema
  - Produces a relation with the same schema of R and S
  - There is a record t in the output of the union operator for each record t appearing in R or S
  - Duplicated records are removed

---

<!-- _class: small -->

# Union

### DegreeCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D105 | Jones | Computer engineering |
| D104 | White | Electronics |

### MasterCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D101 | Red | Electronics |

- Find information relative to the professors of degree courses or master’s degrees
- DegreeCourseProf ∪ MasterCourseProf

---

<!-- _class: small -->

# Union

### DegreeCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D105 | Jones | Computer engineering |
| D104 | White | Electronics |

### MasterCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D101 | Red | Electronics |

⬇

### Result

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D105 | Jones | Computer engineering |
| D104 | White | Electronics |
| D101 | Red | Electronics |

---

# Union

- Mappers
  - For each input record t in R, emit one (key, value) pair with key=t and value=null
  - For each input record t in S, emit one (key, value) pair with key=t and value=null
- Reducers
  - Emit one (key, value) pair for each input (key, [list of values]) pair with key=t and value=null
    - i.e., one single copy of each input record is emitted

---

# Intersection

- R ∩ S
  - R and S have the same schema
  - Produces a relation with the same schema of R and S
  - There is a record t in the output of the intersection operator if and only if t appears in both relations (R and S)

---

<!-- _class: small -->

# Intersection

### DegreeCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D105 | Jones | Computer engineering |
| D104 | White | Electronics |

### MasterCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D101 | Red | Electronics |

- Find information relative to professors teaching both degree courses and master’s courses
- DegreeCourseProf ∩ MasterCourseProf

---

<!-- _class: small -->

# Intersection

### DegreeCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| *D102* | *Smith* | *Computer engineering* |
| D105 | Jones | Computer engineering |
| D104 | White | Electronics |

### MasterCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| *D102* | *Smith* | *Computer engineering* |
| D101 | Red | Electronics |

⬇

### Result

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |

---

# Intersection

- Mappers
  - For each input record t in R, emit one (key, value) pair with key=t and value=“R”
  - For each input record t in S, emit one (key, value) pair with key=t and value=“S”

---

# Intersection

- Reducers
  - Emit one (key, value) pair with key=t and value=null for each input (key, [list of values]) pair with [list of values] containing two values
    - It happens if and only if both R and S contain t

---

# Difference

- R - S
  - R and S have the same schema
  - Produces a relation with the same schema of R and S
  - There is a record t in the output of the difference operator if and only if t appears in R but not in S

---

<!-- _class: small -->

# Difference

### DegreeCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D105 | Jones | Computer engineering |
| D104 | White | Electronics |

### MasterCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D101 | Red | Electronics |

- Find the professors teaching degree courses but not master’s courses
- DegreeCourseProf - MasterCourseProf

---

<!-- _class: small -->

# Difference

### DegreeCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| *D105* | *Jones* | *Computer engineering* |
| *D104* | *White* | *Electronics* |

### MasterCourseProf

| ProfID | PSurname | Department |
|---|---|---|
| D102 | Smith | Computer engineering |
| D101 | Red | Electronics |

⬇

### Result

| ProfID | PSurname | Department |
|---|---|---|
| D105 | Jones | Computer engineering |
| D104 | White | Electronics |

---

# Difference

- Mappers
  - For each input record t in R, emit one (key, value) pair with key=t and value=name of the relation (i.e., R)
  - For each input record t in S, emit one (key, value) pair with key=t and value=name of the relation (i.e., S)
- Two mapper classes are needed
  - One for each relation

---

# Difference

- Reducers
  - Emit one (key, value) pair with key=t and value=null for each input (key, [list of values]) pair with [list of values] containing only the value R
    - It happens if and only if t appears in R but not in S

---

# Join

- The join operators can be implemented by using the Join pattern
  - By using the reduce side or the map side pattern depending on the size of the input relations/tables

---

# Aggregations and Group by

- Aggregations and Group by are implemented by using the Summarization pattern
