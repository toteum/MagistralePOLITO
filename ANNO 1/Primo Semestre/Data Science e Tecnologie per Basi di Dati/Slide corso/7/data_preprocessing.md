---
marp: true
theme: default
paginate: true
size: 4:3
math: katex
footer: "DBMG – Data Base and Data Mining Group of Politecnico di Torino"
style: |
  section {
    background: #ffffff;
    font-size: 26px;
  }
  h1 { color: #333399; }
  li::marker { color: #333399; }
  footer { color: #000080; }
  section.title, section.divider {
    text-align: center;
    justify-content: center;
  }
  section.title h1, section.divider h1 { font-size: 52px; }
  section.small { font-size: 21px; }
  section.tiny { font-size: 18px; }
  table { font-size: 0.8em; margin: 0 auto; }
  th { background: #000080; color: #fff; }
  .red { color: #e00000; }
  .orange { color: #cc6600; font-weight: bold; }
  p.src { position: absolute; bottom: 52px; left: 60px; font-size: 14px; color: #000; margin: 0; }
---

<!-- _class: title -->
<!-- _paginate: false -->

# Data preprocessing

**Elena Baralis, Tania Cerquitelli**
*Politecnico di Torino*

---

# Outline

- Data types and properties
- Data preparation
- Data preparation for document data
- Similarity and dissimilarity
- Correlation

---

<!-- _class: divider -->
<!-- _paginate: false -->

# Data types and properties

---

# What is Data?

- Collection of **data objects** and their **attributes**
- An **attribute** is a property or characteristic of an object
  - Examples: eye color of a person, temperature, etc.
  - Attribute is also known as variable, field, characteristic, dimension, or feature
- A collection of attributes describes an **object**
  - Object is also known as record, point, case, sample, entity, or instance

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

<!-- Columns = Attributes, rows = Objects -->

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Attribute Values

- **Attribute values** are numbers or symbols assigned to an attribute for a particular object
- Distinction between attributes and attribute values
  - Same attribute can be mapped to different attribute values
    - Example: height can be measured in feet or meters
  - Different attributes can be mapped to the same set of values
    - Example: Attribute values for ID and age are integers
    - But properties of attribute values can be different

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Attribute types

- There are different types of attributes
  - <span class="red">Nominal</span>
    - Examples: ID numbers, eye color, zip codes
  - <span class="red">Ordinal</span>
    - Examples: rankings (e.g., taste of potato chips on a scale from 1-10), grades, height in {tall, medium, short}
  - <span class="red">Interval</span>
    - Examples: calendar dates
  - <span class="red">Ratio</span>
    - Examples: temperature in Kelvin, length, time, counts

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Properties of Attribute Values

- The type of an attribute depends on which of the following properties it possesses:
  - Distinctness: $=\ \neq$
  - Order: $<\ >$
  - Addition: $+\ -$
  - Multiplication: $*\ /$

<br>

- Nominal attribute: distinctness
- Ordinal attribute: distinctness & order
- Interval attribute: distinctness, order & addition
- Ratio attribute: all 4 properties

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

<!-- _class: small -->

# Discrete and Continuous Attributes

- Discrete Attribute
  - Has only a finite or countably infinite set of values
  - Examples: zip codes, counts, or the set of words in a collection of documents
  - Often represented as integer variables
  - Note: <span class="red">binary attributes</span> are a special case of discrete attributes
- Continuous Attribute
  - Has real numbers as attribute values
  - Examples: temperature, height, or weight
  - Practically, real values can only be measured and represented using a finite number of digits
  - Continuous attributes are typically represented as floating-point variables

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# More Complicated Examples

- ID numbers
  - Nominal, ordinal, or interval?
- Number of cylinders in an automobile engine
  - Nominal, ordinal, or ratio?

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: small -->

# Key Messages for Attribute Types

- The types of operations you choose should be "meaningful" for the type of data you have
  - Distinctness, order, meaningful intervals, and meaningful ratios are only four properties of data
  - The data type you see – often numbers or strings – may not capture all the properties or may suggest properties that are not there
  - Analysis may depend on these other properties of the data
    - Many statistical analyses depend only on the distribution
  - Many times what is meaningful is measured by statistical significance
  - But in the end, what is meaningful is measured by the domain

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Data set types

- Record
  - Tables
  - Document Data
  - Transaction Data
- Graph
  - World Wide Web
  - Molecular Structures
- Ordered
  - Spatial Data
  - Temporal Data
  - Sequential Data
  - Genetic Sequence Data

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

<!-- _class: small -->

# Tabular Data

- A collection of records
  - Each record is characterized by a fixed set of attributes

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

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Document data

- It includes <span class="red">textual data</span> that can be **semi-structured** or **unstructured**
  - Plain text can be organized in sentences, paragraphs, sections, documents
- Text acquired in different contexts may have a structure and/or a semantics
  - **Web pages** are enriched with tags
  - **Documents in digital libraries** are enriched with metadata
  - **E-learning documents** can be annotated or partly highglihted

---

<!-- _class: small -->

# Document Data

- Each document becomes a 'term' vector
  - each term is a component (attribute) of the vector,
  - the value of each component is the number of times the corresponding term occurs in the document.

| | team | coach | play | ball | score | game | win | lost | timeout | season |
|---|---|---|---|---|---|---|---|---|---|---|
| Document 1 | 3 | 0 | 5 | 0 | 2 | 6 | 0 | 2 | 0 | 2 |
| Document 2 | 0 | 7 | 0 | 2 | 1 | 0 | 0 | 3 | 0 | 0 |
| Document 3 | 0 | 1 | 0 | 0 | 1 | 2 | 2 | 0 | 3 | 0 |

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

<!-- _class: small -->

# Transaction Data

- A special type of record data, where
  - each record (transaction) involves a set of items.
  - For example, consider a grocery store. The set of products purchased by a customer during one shopping trip constitute a transaction, while the individual products that were purchased are the items.

| TID | Items |
|---|---|
| 1 | Bread, Coke, Milk |
| 2 | Beer, Bread |
| 3 | Beer, Coke, Diaper, Milk |
| 4 | Beer, Bread, Diaper, Milk |
| 5 | Coke, Diaper, Milk |

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Graph Data

- Examples: Generic graph, a molecule, and webpages

<!-- Figures omitted: a generic weighted graph (edge weights 5, 2, 1, 2, 5), the benzene molecule C6H6, and linked webpages ("Useful Links", "Knowledge Discovery and Data Mining Bibliography", "Book References in Data Mining and Knowledge Discovery", "General Data Mining") -->

**Benzene Molecule: C6H6**

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Ordered Data

- Sequences of transactions

```
(A B)  (D)  (C E)
(B D)  (C)  (E)
(C D)  (B)  (A E)
```

Each parenthesized group, e.g. `(C D)`, is *an element of the sequence*; the letters inside are *items/events*.

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Ordered Data

- Genomic sequence data

```
GGTTCCGCCTTCAGCCCCGCGCC
CGCAGGGCCCGCCCCGCGCCGTC
GAGAAGGGCCCGCCTGGCGGGCG
GGGGGAGGCGGGGCCGCCCGAGC
CCAACCGAGTCCGACCAGGTGCC
CCCTCTGCTCGGCCTAGACCTGA
GCTCATTAGGCGGCAGCGGACAG
GCCAAGTAGAACACGCGAAGCGC
TGGGCTGCCTGCTGCGACCAGGG
```

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Ordered Data

- Spatio-Temporal Data

<!-- Figure omitted: world map of the average monthly temperature of land and ocean (Jan) -->

**Average Monthly Temperature of land and ocean**

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

<!-- _class: small -->

# Data Quality

- Poor data quality negatively affects many data processing efforts

> "The most important point is that poor data quality is an unfolding disaster. Poor data quality costs the typical company at least ten percent (10%) of revenue; twenty percent (20%) is probably a better estimate."
> — Thomas C. Redman, DM Review, August 2004

- Data mining example: a classification model for detecting people who are loan risks is built using poor data
  - Some credit-worthy candidates are denied loans
  - More loans are given to individuals that default

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Data Quality

- What kinds of data quality problems?
- How can we detect problems with the data?
- What can we do about these problems?

<br>

- Examples of data quality problems
  - Noise and outliers
  - Missing values
  - Duplicate data
  - Wrong data

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Noise

- Noise refers to modification of original values
  - Examples: distortion of a person's voice when talking on a poor phone and "snow" on television screen

<!-- Figures omitted: "Two Sine Waves" (left) and "Two Sine Waves + Noise" (right), amplitude vs. Time (seconds) -->

**Two Sine Waves** · **Two Sine Waves + Noise**

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Outliers

- **Outliers** are data objects with characteristics that are considerably different than most of the other data objects in the data set
  - **Case 1:** Outliers are noise that interferes with data analysis
  - **Case 2:** Outliers are the goal of our analysis
    - Credit card fraud
    - Intrusion detection

<!-- Figure omitted: scatter plot with several dense point clusters and three isolated outlier points -->

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Missing Values

- Reasons for missing values
  - Information is not collected (e.g., people decline to give their age and weight)
  - Attributes may not be applicable to all cases (e.g., annual income is not applicable to children)
- Handling missing values
  - Eliminate data objects or variables
  - Estimate missing values
    - Example: time series of temperature
  - Ignore the missing value during analysis

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Duplicate Data

- Data set may include data objects that are duplicates, or almost duplicates of one another
  - Major issue when merging data from heterogeneous sources
- Examples
  - Different words/abbreviations for the same concept (e.g., Street, St.)
- Data cleaning
  - Process of dealing with duplicate data issues
- When should duplicate data not be removed?

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: divider -->
<!-- _paginate: false -->

# Data preparation

---

# Data Preprocessing

- Aggregation
- Sampling
- Dimensionality Reduction
- Feature subset selection
- Feature creation
- Discretization and Binarization
- Attribute Transformation

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Aggregation

- Combining two or more attributes (or objects) into a single attribute (or object)

<br>

- Purpose
  - Data reduction
    - Reduce the number of attributes or objects
  - Change of scale
    - Cities aggregated into regions, states, countries, etc
  - More "stable" data
    - Aggregated data tends to have less variability

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

<!-- _class: small -->

# Example: Precipitation in Australia

- The next slide shows precipitation in Australia from the period 1982 to 1993
  - A histogram for the standard deviation of average monthly precipitation for 3,030 0.5° by 0.5° grid cells in Australia
  - A histogram for the standard deviation of the average yearly precipitation for the same locations.
- The average yearly precipitation has less variability than the average monthly precipitation.
- All precipitation measurements (and their standard deviations) are in centimeters.

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Aggregation

**Variation of Precipitation in Australia**

<!-- Figures omitted: two histograms (x = Standard Deviation, y = Number of Land Locations) -->

- **Standard Deviation of Average Monthly Precipitation** (left histogram, wide spread, up to ≈17)
- **Standard Deviation of Average Yearly Precipitation** (right histogram, concentrated below ≈4)

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Data reduction

- Generates a reduced representation of the dataset
- This representation is smaller in volume, but it can provide similar analytical results
  - sampling
    - reduces the cardinality of the set
  - feature selection
    - reduces the number of attributes
  - discretization
    - reduces the cardinality of the attribute domain

---

<!-- _class: small -->

# Sampling

- Sampling is the main technique employed for data selection.
  - It is often used for both the preliminary investigation of the data and the final data analysis.
- Statisticians sample because <span class="red">obtaining</span> the entire set of data of interest is too expensive or time consuming.
- Sampling is used in data mining because <span class="red">processing</span> the entire set of data of interest is too expensive or time consuming.

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Sampling …

- The key principle for effective sampling is the following:
  - using a sample will work almost as well as using the entire data set, if the sample is representative
  - A sample is representative if it has approximately the same property (of interest) as the original set of data

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Sample Size: examples

<!-- Figures omitted: the same 2D point set shown with 8000 points, 2000 points and 500 points -->

**8000 points** · **2000 Points** · **500 Points**

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: small -->

# Types of Sampling

- Simple Random Sampling
  - There is an equal probability of selecting any particular item
  - Sampling without replacement
    - As each item is selected, it is removed from the population
  - Sampling with replacement
    - Objects are not removed from the population as they are selected for the sample.
    - In sampling with replacement, the same object can be picked up more than once
- Stratified sampling
  - Split the data into several partitions; then draw random samples from each partition

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Curse of Dimensionality

- When dimensionality increases, data becomes increasingly sparse in the space that it occupies
- Definitions of density and distance between points, which is critical for clustering and outlier detection, become less meaningful

<!-- Figure omitted: plot of log10((MAX_DIST − MIN_DIST) / MIN_DIST) vs. Number of dimensions (2 to 50), decreasing curve -->

- Randomly generate 500 points
- Compute difference between max and min distance between any pair of points

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Dimensionality Reduction

- Purpose
  - Avoid curse of dimensionality
  - Reduce amount of time and memory required by data mining algorithms
  - Allow data to be more easily visualized
  - May help to eliminate irrelevant features or reduce noise

<br>

- Techniques
  - Principal Component Analysis (PCA)
  - Singular Value Decomposition
  - Others: supervised and non-linear techniques

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Dimensionality Reduction: PCA

- Goal is to find a projection that captures the largest amount of variation in data

<!-- Figure omitted: 2D scatter (axes x1, x2) with an elongated cloud of points and the principal direction vector e -->

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Dimensionality Reduction: PCA

<!-- Figure omitted: 512×512 example image shown at 256 components -->

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: small -->

# Feature Subset Selection

- Another way to reduce dimensionality of data

<br>

- Redundant features
  - duplicate much or all of the information contained in one or more other attributes
  - Example: purchase price of a product and the amount of sales tax paid

<br>

- Irrelevant features
  - contain no information that is useful for the data mining task at hand
  - Example: students' ID is irrelevant to the task of predicting students' GPA

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Feature Subset Selection

- Techniques
  - Brute-force approach
    - Try all possible feature subsets as input to data mining algorithm
  - Embedded approaches
    - Feature selection occurs naturally as part of the data mining algorithm
  - Filter approaches
    - Features are selected before data mining algorithm is run
  - Wrapper approaches
    - Use the data mining algorithm as a black-box to find best subset of attributes

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Feature Creation

- Create new attributes that can capture the important information in a data set much more efficiently than the original attributes

<br>

- Three general methodologies
  - Feature Extraction
    - domain-specific
  - Mapping Data to New Space
  - Feature Construction
    - combining features

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Mapping Data to a New Space

- Fourier transform
- Wavelet transform

<!-- Figures omitted: "Two Sine Waves", "Two Sine Waves + Noise" and the "Frequency" plot (two clear peaks) -->

**Two Sine Waves** · **Two Sine Waves + Noise** · **Frequency**

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Discretization

- <span class="red">Discretization</span> is the process of converting a continuous attribute into an ordinal attribute
  - A potentially infinite number of values are mapped into a small number of categories
  - Discretization is commonly used in classification
    - Many classification algorithms work best if both the independent and dependent variables have only a few values

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: small -->

# Iris Sample Data Set

- Iris Plant data set
  - Can be obtained from the UCI Machine Learning Repository
    http://www.ics.uci.edu/~mlearn/MLRepository.html
  - From the statistician Douglas Fisher
  - Three flower types (classes)
    - Setosa
    - Versicolour
    - Virginica
  - Four (non-class) attributes
    - Sepal width and length
    - Petal width and length

<!-- Photo omitted. Caption: Virginica. Robert H. Mohlenbrock. USDA NRCS. 1995. Northeast wetland flora: Field office guide to plant species. Northeast National Technical Center, Chester, PA. Courtesy of USDA NRCS Wetland Science Institute. -->

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Discretization: Iris Example

<!-- Figure omitted: scatter plot Petal Length (cm) vs Petal Width (cm) for Setosa, Versicolour, Virginica, with dashed discretization boundaries at petal width 0.75, 1.75 and petal length 2.5, 5 -->

- Petal width low or petal length low implies Setosa.
- Petal width medium or petal length medium implies Versicolour.
- Petal width high or petal length high implies Virginica.

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Discretization: Iris Example …

- How can we tell what the best discretization is?
  - <span class="orange">Unsupervised discretization:</span> find breaks in the data values
    - Example: Petal Length

<!-- Figure omitted: histogram of Petal Length (x: 0–8, y: Counts 0–50) -->

  - <span class="orange">Supervised discretization:</span> Use class labels to find breaks

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Discretization

- Examples of <span class="orange">unsupervised discretization</span> techniques
  - N intervals with the same width $W=(v_{max}-v_{min})/N$
    - Easy to implement
    - It can be badly affected by outliers and sparse data
    - Incremental approach
  - N intervals with (approximately) the same cardinality
    - It better fits sparse data and outliers
    - Non incremental approach
  - clustering
    - It fits well sparse data and outliers
  - analysis of data distribution
    - e.g., 4 intervals, one for each quartile

---

# Example: unsupervised discretization technique

<!-- Figure omitted: 1D data (random y component added to reduce overlap) -->

**Data consists of four groups of points and two outliers. Data is one-dimensional, but a random y component is added to reduce overlap.**

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Example: unsupervised discretization technique

<!-- Figure omitted: same data with dashed cut lines at 5, 10, 15 -->

**<span class="orange">Equal interval width</span> approach used to obtain 4 values.**

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Example: unsupervised discretization technique

<!-- Figure omitted: same data with dashed cut lines at ≈5.3, 9, 14.8 -->

**<span class="orange">Equal frequency</span> approach used to obtain 4 values.**

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Example: unsupervised discretization technique

<!-- Figure omitted: same data with dashed cut lines at ≈6.7, 9, 13 -->

**<span class="orange">K-means</span> approach to obtain 4 values.**

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Binarization

- Binarization maps an attribute into one or more binary variables
- <span class="red">Continuous</span> attribute: first map the attribute to a categorical one
  - Example: height measured as {low, medium, high}
- <span class="red">Categorical</span> attribute
  - Mapping to a set of binary attributes
  - Example: Low, medium, high as 1 0 0, 0 1 0, 0 0 1
  - <span class="red">One-hot encoding</span>
    - Only 1 bit takes value 1
    - It represents the specific value taken by the attribute

---

<!-- _class: small -->

# Attribute Transformation

- An <span class="orange">attribute transform</span> is a function that maps the entire set of values of a given attribute to a new set of replacement values such that each old value can be identified with one of the new values
  - Simple functions: $x^k$, $\log(x)$, $e^x$, $|x|$
- <span class="orange">Normalization</span>
  - Refers to various techniques to adjust to differences among attributes in terms of frequency of occurrence, mean, variance, range
  - Take out unwanted, common signal, e.g., seasonality
- In statistics, <span class="orange">standardization</span> refers to subtracting off the means and dividing by the standard deviation

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Normalization

- It is a type of data transformation
  - The values of an attribute are scaled so as to fall within a small specified range, typically [-1,+1] or [0,+1]
- Techniques
  - min-max normalization

$$v'=\frac{v-min_A}{max_A-min_A}\,(new\_max_A-new\_min_A)+new\_min_A$$

  - z-score normalization

$$v'=\frac{v-mean_A}{stand\_dev_A}$$

  - decimal scaling

$$v'=\frac{v}{10^{j}} \qquad j \text{ is the smallest integer such that } \max(|v'|)<1$$

---

<!-- _class: small -->

# Example: Sample Time Series of Plant Growth

<!-- Figure omitted: NPP time series (1982–1994) for Minneapolis, Atlanta and Sao Paolo, Brazil -->

**Net Primary Production (NPP)** is a measure of plant growth used by ecosystem scientists.

**Correlations between time series**

| | Minneapolis | Atlanta | Sao Paolo |
|---|---|---|---|
| Minneapolis | 1.0000 | 0.7591 | -0.7581 |
| Atlanta | 0.7591 | 1.0000 | -0.5739 |
| Sao Paolo | -0.7581 | -0.5739 | 1.0000 |

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: small -->

# Example: Sample Time Series of Plant Growth

<!-- Figure omitted: NPP anomaly time series (1982–1994) for Minneapolis, Atlanta and Sao Paolo, Brazil -->

Normalized using monthly Z Score: subtract off monthly mean and divide by monthly standard deviation

**Correlations between time series**

| | Minneapolis | Atlanta | Sao Paolo |
|---|---|---|---|
| Minneapolis | 1.0000 | 0.0492 | 0.0906 |
| Atlanta | 0.0492 | 1.0000 | -0.0154 |
| Sao Paolo | 0.0906 | -0.0154 | 1.0000 |

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: divider -->
<!-- _paginate: false -->

# Similarity and dissimilarity

---

<!-- _class: small -->

# Similarity and Dissimilarity

- Similarity
  - Numerical measure of how alike two data objects are
  - Is higher when objects are more alike
  - Often falls in the range [0,1]
- Dissimilarity
  - Numerical measure of how different are two data objects
  - Lower when objects are more alike
  - Minimum dissimilarity is often 0
  - Upper limit varies
- Proximity refers to a similarity or dissimilarity

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

<!-- _class: small -->

# Similarity/Dissimilarity for Simple Attributes

The following table shows the similarity and dissimilarity between two objects, $x$ and $y$, with respect to a single, simple attribute.

| Attribute Type | Dissimilarity | Similarity |
|---|---|---|
| Nominal | $d=\begin{cases}0 & \text{if } x=y\\ 1 & \text{if } x\neq y\end{cases}$ | $s=\begin{cases}1 & \text{if } x=y\\ 0 & \text{if } x\neq y\end{cases}$ |
| Ordinal | $d=\lvert x-y\rvert/(n-1)$ (values mapped to integers 0 to $n-1$, where $n$ is the number of values) | $s=1-d$ |
| Interval or Ratio | $d=\lvert x-y\rvert$ | $s=-d,\ s=\frac{1}{1+d},\ s=e^{-d},\ s=1-\frac{d-min\_d}{max\_d-min\_d}$ |

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Euclidean Distance

- Euclidean Distance

$$d(\mathbf{x},\mathbf{y})=\sqrt{\sum_{k=1}^{n}(x_k-y_k)^2}$$

where $n$ is the number of dimensions (attributes) and $x_k$ and $y_k$ are, respectively, the $k^{th}$ attributes (components) of data objects $\mathbf{x}$ and $\mathbf{y}$.

- Standardization is necessary, if scales differ.

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: small -->

# Euclidean Distance

<!-- Figure omitted: scatter plot of p1(0,2), p2(2,0), p3(3,1), p4(5,1) -->

| point | x | y |
|---|---|---|
| p1 | 0 | 2 |
| p2 | 2 | 0 |
| p3 | 3 | 1 |
| p4 | 5 | 1 |

**Distance Matrix**

| | p1 | p2 | p3 | p4 |
|---|---|---|---|---|
| p1 | 0 | 2.828 | 3.162 | 5.099 |
| p2 | 2.828 | 0 | 1.414 | 3.162 |
| p3 | 3.162 | 1.414 | 0 | 2 |
| p4 | 5.099 | 3.162 | 2 | 0 |

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Minkowski Distance

- Minkowski Distance is a generalization of Euclidean Distance

$$d(\mathbf{x},\mathbf{y})=\left(\sum_{k=1}^{n}\lvert x_k-y_k\rvert^{r}\right)^{1/r}$$

Where $r$ is a parameter, $n$ is the number of dimensions (attributes) and $x_k$ and $y_k$ are, respectively, the $k^{th}$ attributes (components) or data objects $\mathbf{x}$ and $\mathbf{y}$.

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: small -->

# Minkowski Distance: Examples

- $r = 1$. City block (Manhattan, taxicab, $L_1$ norm) distance
  - A common example of this is the Hamming distance, which is just the number of bits that are different between two binary vectors
- $r = 2$. Euclidean distance
- $r \to \infty$. "supremum" ($L_{max}$ norm, $L_\infty$ norm) distance
  - This is the maximum difference between any component of the vectors
- Do not confuse $r$ with $n$, i.e., all these distances are defined for all numbers of dimensions.

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: tiny -->

# Minkowski Distance

| point | x | y |
|---|---|---|
| p1 | 0 | 2 |
| p2 | 2 | 0 |
| p3 | 3 | 1 |
| p4 | 5 | 1 |

| L1 | p1 | p2 | p3 | p4 |
|---|---|---|---|---|
| p1 | 0 | 4 | 4 | 6 |
| p2 | 4 | 0 | 2 | 4 |
| p3 | 4 | 2 | 0 | 2 |
| p4 | 6 | 4 | 2 | 0 |

| L2 | p1 | p2 | p3 | p4 |
|---|---|---|---|---|
| p1 | 0 | 2.828 | 3.162 | 5.099 |
| p2 | 2.828 | 0 | 1.414 | 3.162 |
| p3 | 3.162 | 1.414 | 0 | 2 |
| p4 | 5.099 | 3.162 | 2 | 0 |

| L∞ | p1 | p2 | p3 | p4 |
|---|---|---|---|---|
| p1 | 0 | 2 | 3 | 5 |
| p2 | 2 | 0 | 1 | 3 |
| p3 | 3 | 1 | 0 | 2 |
| p4 | 5 | 3 | 2 | 0 |

**Distance Matrix**

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Common Properties of a Distance

- Distances, such as the Euclidean distance, have some well-known properties.
  1. $d(\mathbf{x},\mathbf{y}) \ge 0$ for all $x$ and $y$ and $d(\mathbf{x},\mathbf{y}) = 0$ only if $\mathbf{x}=\mathbf{y}$. (Positive definiteness)
  2. $d(\mathbf{x},\mathbf{y}) = d(\mathbf{y},\mathbf{x})$ for all $\mathbf{x}$ and $\mathbf{y}$. (Symmetry)
  3. $d(\mathbf{x},\mathbf{z}) \le d(\mathbf{x},\mathbf{y}) + d(\mathbf{y},\mathbf{z})$ for all points $\mathbf{x}$, $\mathbf{y}$, and $\mathbf{z}$. (Triangle Inequality)

  where $d(\mathbf{x},\mathbf{y})$ is the distance (dissimilarity) between points (data objects) $\mathbf{x}$ and $\mathbf{y}$.
- A distance that satisfies these properties is a <span class="red">metric</span>

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Common Properties of a Similarity

- Similarities also have some well known properties
  1. $s(\mathbf{x},\mathbf{y}) = 1$ (or maximum similarity) only if $\mathbf{x}=\mathbf{y}$
  2. $s(\mathbf{x},\mathbf{y}) = s(\mathbf{y},\mathbf{x})$ for all $\mathbf{x}$ and $\mathbf{y}$ (symmetry)

  where $s(\mathbf{x},\mathbf{y})$ is the similarity between points (data objects) $\mathbf{x}$ and $\mathbf{y}$

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Mahalanobis Distance

$$\mathbf{mahalanobis}(\mathbf{x},\mathbf{y}) = (\mathbf{x}-\mathbf{y})^{T}\,\Sigma^{-1}\,(\mathbf{x}-\mathbf{y})$$

$\Sigma$ is the covariance matrix

<!-- Figure omitted: 2D scatter plot (x, y) of a correlated Gaussian-like cloud with two red points far apart on the diagonal -->

**For red points, the Euclidean distance is 14.7, Mahalanobis distance is 6.**

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Mahalanobis Distance

<!-- Figure omitted: scatter plot with points A, B, C -->

**Covariance Matrix:**

$$\Sigma=\begin{bmatrix}0.3 & 0.2\\ 0.2 & 0.3\end{bmatrix}$$

- **A:** (0.5, 0.5)
- **B:** (0, 1)
- **C:** (1.5, 1.5)

**Mahal(A,B) = 5**
**Mahal(A,C) = 4**

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: small -->

# Similarity Between Binary Vectors

- Common situation is that objects $p$ and $q$ have only binary attributes
- Compute similarities using the following quantities
  - $M_{01}$ = the number of attributes where p was 0 and q was 1
  - $M_{10}$ = the number of attributes where p was 1 and q was 0
  - $M_{00}$ = the number of attributes where p was 0 and q was 0
  - $M_{11}$ = the number of attributes where p was 1 and q was 1
- Simple Matching and Jaccard Coefficients

$$SMC = \frac{\text{number of matches}}{\text{number of attributes}} = \frac{M_{11}+M_{00}}{M_{01}+M_{10}+M_{11}+M_{00}}$$

$$J = \frac{\text{number of 11 matches}}{\text{number of not-both-zero attributes values}} = \frac{M_{11}}{M_{01}+M_{10}+M_{11}}$$

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

<!-- _class: small -->

# SMC versus Jaccard: Example

$p$ = 1 0 0 0 0 0 0 0 0 0
$q$ = 0 0 0 0 0 0 1 0 0 1

- $M_{01}$ = 2 (the number of attributes where p was 0 and q was 1)
- $M_{10}$ = 1 (the number of attributes where p was 1 and q was 0)
- $M_{00}$ = 7 (the number of attributes where p was 0 and q was 0)
- $M_{11}$ = 0 (the number of attributes where p was 1 and q was 1)

$$SMC=\frac{M_{11}+M_{00}}{M_{01}+M_{10}+M_{11}+M_{00}}=\frac{0+7}{2+1+0+7}=0.7$$

$$J=\frac{M_{11}}{M_{01}+M_{10}+M_{11}}=\frac{0}{2+1+0}=0$$

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

<!-- _class: small -->

# Cosine Similarity

- If $d_1$ and $d_2$ are two document vectors, then

$$\cos(d_1,d_2)=\frac{d_1\bullet d_2}{\lVert d_1\rVert\,\lVert d_2\rVert}$$

  where $\bullet$ indicates vector dot product and $\lVert d\rVert$ is the norm of vector $d$
- Example:

  $d_1$ = 3 2 0 5 0 0 0 2 0 0
  $d_2$ = 1 0 0 0 0 0 0 1 0 2

  $d_1\bullet d_2 = 3\cdot1+2\cdot0+0\cdot0+5\cdot0+0\cdot0+0\cdot0+0\cdot0+2\cdot1+0\cdot0+0\cdot2 = 5$
  $\lVert d_1\rVert=(3\cdot3+2\cdot2+0\cdot0+5\cdot5+0\cdot0+0\cdot0+0\cdot0+2\cdot2+0\cdot0+0\cdot0)^{0.5}=(42)^{0.5}=6.481$
  $\lVert d_2\rVert=(1\cdot1+0\cdot0+0\cdot0+0\cdot0+0\cdot0+0\cdot0+0\cdot0+1\cdot1+0\cdot0+2\cdot2)^{0.5}=(6)^{0.5}=2.245$

  $\cos(d_1,d_2)=.3150$

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

<!-- _class: small -->

# General Approach for Combining Similarities

- Sometimes attributes are of many different types, but an overall similarity is needed.

1. For the $k^{th}$ attribute, compute a similarity, $s_k(\mathbf{x},\mathbf{y})$, in the range [0, 1].
2. Define an indicator variable, $\delta_k$, for the $k^{th}$ attribute as follows:
   - $\delta_k = 0$ if the $k^{th}$ attribute is an asymmetric attribute and both objects have a value of 0, or if one of the objects has a missing value for the kth attribute
   - $\delta_k = 1$ otherwise
3. Compute

$$\text{similarity}(\mathbf{x},\mathbf{y})=\frac{\sum_{k=1}^{n}\delta_k\,s_k(\mathbf{x},\mathbf{y})}{\sum_{k=1}^{n}\delta_k}$$

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

# Using Weights to Combine Similarities

- May not want to treat all attributes the same.
  - Use non-negative weights $\omega_k$

$$similarity(\mathbf{x},\mathbf{y})=\frac{\sum_{k=1}^{n}\omega_k\,\delta_k\,s_k(\mathbf{x},\mathbf{y})}{\sum_{k=1}^{n}\omega_k\,\delta_k}$$

- Can also define a weighted form of distance

$$d(\mathbf{x},\mathbf{y})=\left(\sum_{k=1}^{n}w_k\lvert x_k-y_k\rvert^{r}\right)^{1/r}$$

<p class="src">From: Tan, Steinbach, Kumar, Introduction to Data Mining, McGraw Hill 2006</p>

---

<!-- _class: divider -->
<!-- _paginate: false -->

# Correlation

---

# Data correlation

- Measure of the linear relationship between two data objects
  - having binary or continuous variables
- Useful during the data exploration phase
  - To be better aware of data properties
- Analysis of feature correlation
  - Correlated features should be removed
    - simplifying the next analytics steps
    - improving the performance of the data-driven algorithms

---

<!-- _class: small -->

# Pearson's correlation

$$\mathrm{corr}(\mathbf{x},\mathbf{y})=\frac{\mathrm{covariance}(\mathbf{x},\mathbf{y})}{\mathrm{standard\_deviation}(\mathbf{x})*\mathrm{standard\_deviation}(\mathbf{y})}=\frac{s_{xy}}{s_x\,s_y},$$

where we are using the following standard statistical notation and definitions

$$\mathrm{covariance}(\mathbf{x},\mathbf{y})=s_{xy}=\frac{1}{n-1}\sum_{k=1}^{n}(x_k-\overline{x})(y_k-\overline{y})$$

$$\mathrm{standard\_deviation}(\mathbf{x})=s_x=\sqrt{\frac{1}{n-1}\sum_{k=1}^{n}(x_k-\overline{x})^2}$$

$$\mathrm{standard\_deviation}(\mathbf{y})=s_y=\sqrt{\frac{1}{n-1}\sum_{k=1}^{n}(y_k-\overline{y})^2}$$

$$\overline{x}=\frac{1}{n}\sum_{k=1}^{n}x_k \text{ is the mean of } \mathbf{x} \qquad \overline{y}=\frac{1}{n}\sum_{k=1}^{n}y_k \text{ is the mean of } \mathbf{y}$$

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

# Visually Evaluating Correlation

<!-- Figure omitted: grid of scatter plots with correlation values from −1.00 to 1.00 in steps of 0.10 -->

Scatter plots showing the similarity from –1 to 1.

Perfect linear correlation when value is 1 or -1

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>

---

<!-- _class: small -->

# Drawback of Correlation

- $\mathbf{x}$ = (-3, -2, -1, 0, 1, 2, 3)
- $\mathbf{y}$ = (9, 4, 1, 0, 1, 4, 9)

  $y_i = x_i^2$
- mean($\mathbf{x}$) = 0, mean($\mathbf{y}$) = 4
- std($\mathbf{x}$) = 2.16, std($\mathbf{y}$) = 3.74

corr = (-3)(5)+(-2)(0)+(-1)(-3)+(0)(-4)+(1)(-3)+(2)(0)+3(5) / ( 6 * 2.16 * 3.74 ) = 0

<p class="src">From: Tan, Steinbach, Karpatne, Kumar, Introduction to Data Mining 2nd Ed., McGraw Hill 2018</p>
