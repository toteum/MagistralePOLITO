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
  ul > li::marker { color: #f0ad00; }
  ul ul > li::marker { color: #5bb4cf; }
  ul ul ul > li::marker { color: #e8788a; }
  ul ul ul ul > li::marker { color: #6dbb6d; }
  blockquote {
    background: #d9ead3;
    border: 1px solid #000;
    box-shadow: 5px 5px 0 #808080;
    padding: 0.4em 0.9em;
    margin: 0.4em 0 0.4em 1em;
    font-size: 0.75em;
    color: #000;
    display: inline-block;
  }
  mark {
    background: none;
    color: #e00000;
  }
  section.small { font-size: 26px; }
---

# Exercise #15

- Dictionary – Mapping word - integer
  - Input: a collection of news (textual files)
  - Output:
    - List of distinct words occurring in the collection associated with a set of unique integers
      - Each word is associated with a unique integer (and viceversa)

---

# Exercise #15 - Example

- Input file

  > Toy example<br>file for Hadoop.<br>Hadoop running<br>example.

- Output

  > (example, 1)<br>(file , 2)<br>(for , 3)<br>(hadoop , 4)<br>(running , 5)<br>(toy , 6)

---

<!-- _class: small -->

# Exercise #21

- Stopword elimination problem
  - Input:
    - A large textual file containing one sentence per line
    - A small file containing a set of stopwords
      - One stopword per line
  - Output:
    - A textual file containing the same sentences of the large input file without the words appearing in the small file
    - The order of the sentences in the output file can be different from the order of the sentences in the input file

---

# Exercise #21 - Example

- Input files
  - Large file

    > This is <mark>the</mark> first sentence <mark>and</mark> it contains some stopwords<br>Second sentence with <mark>a</mark> stopword here <mark>and</mark> another here<br>Third sentence of <mark>the</mark> stopword example

  - Stopword file

    > a<br>an<br>and<br>the

---

# Exercise #21 - Example

- Output file

  > This is  first sentence it contains some stopwords<br>Second sentence with stopword here another here<br>Third sentence of stopword example

---

# Exercise #27

- Output:
  - One record for each user with the following format
    - The original information about the user plus the category assigned to the user by means of the business rules
    - Since the rules are mutually exclusive, there is only one rule applicable for each user
    - If no rules is applicable/satisfied by a user, assign the user to the “Unknown” category

---

<!-- _class: small -->

# Exercise #27 - Example

- Users

  > User#1,John,Smith,M,1934,New York,Bachelor<br>User#2,Paul,Jones,M,1956,Dallas,College<br>User#3,Jenny,Smith,F,1934,Philadelphia,Bachelor<br>User#4,Laura,White,F,1926,New York,Doctorate

- Business rules

  > Gender=M and YearOfBirth=1934 -> Category#1<br>Gender=M and YearOfBirth=1956 -> Category#3<br>Gender=F and YearOfBirth=1934 -> Category#2<br>Gender=F and YearOfBirth=1956 -> Category#3

---

<!-- _class: small -->

# Exercise #27 - Example

- Output

  > User#1,John,Smith,M,1934,New York,Bachelor,Category#1<br>User#2,Paul,Jones,M,1956,Dallas,College,Category#3<br>User#3,Jenny,Smith,F,1934,Los Angleses,Bachelor,Category#2<br>User#4,Laura,White,F,1926,New York,Doctorate,Unknown
