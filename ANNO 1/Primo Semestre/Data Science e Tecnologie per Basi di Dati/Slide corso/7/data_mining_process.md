---
marp: true
theme: default
paginate: true
size: 4:3
style: |
  section {
    background: #ffffff;
    font-size: 30px;
  }
  h1 {
    color: #333399;
  }
  section.title {
    text-align: center;
    justify-content: center;
  }
  section.title h1 {
    font-size: 56px;
  }
  li::marker {
    color: #333399;
  }
  .red {
    color: #e00000;
  }
  footer {
    color: #000080;
  }
footer: "DBMG – Data Base and Data Mining Group of Politecnico di Torino"
---

<!-- _class: title -->
<!-- _paginate: false -->

# The data mining process

**Elena Baralis**
*Politecnico di Torino*

---

# Data mining

- Non trivial extraction of
  - implicit
  - previously unknown
  - potentially useful

  information from available data
- Extraction is automatic
  - performed by appropriate algorithms
- Extracted information is represented by means of abstract models
  - denoted as <span class="red"><em>pattern</em></span>

---

# Knowledge Discovery Process

`data` → **selection** → `selected data` → **preprocessing** → `preprocessed data` → **transformation** → `transformed data` → **data mining** → `pattern` → **interpretation** → `knowledge`

<br>

**KDD** = <span class="red">K</span>nowledge <span class="red">D</span>iscovery from <span class="red">D</span>ata

---

# Analysis techniques

- Descriptive methods
  - Extract interpretable models describing data
  - Example: client segmentation
- Predictive methods
  - Exploit some known variables to predict unknown or future values of (other) variables
  - Example: "spam" email detection

---

# Analysis techniques

- Association rule extraction
- Classification
  - training data → **model** → classification of unclassified data → classified data
- Clustering
