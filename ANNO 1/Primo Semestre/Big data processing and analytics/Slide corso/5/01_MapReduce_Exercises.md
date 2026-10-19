---
marp: true
theme: default
paginate: true
size: 4:3
style: |
  section {
    font-family: 'Segoe UI', Calibri, Arial, sans-serif;
    font-size: 30px;
    justify-content: flex-start;
  }
  section h1 {
    font-weight: 700;
    border-bottom: 3px solid #000;
    padding-bottom: 12px;
    margin-bottom: 24px;
  }
  ul { list-style: square; }
  ul li::marker { color: #f4b000; }
  ul ul li::marker { color: #5ab4cc; }
  ul ul ul li::marker { color: #e8758a; }
  pre {
    background: #d8e9b2;
    border: 1px solid #000;
    box-shadow: 6px 6px 0 #808080;
    font-size: 24px;
    width: fit-content;
    padding: 16px 40px 16px 16px;
  }
  code { color: #000; }
  .hl { color: #0070c0; font-weight: bold; }
  .red { color: #e00000; }
---

# Exercise #4

- PM10 pollution analysis per city zone
- Input: a (structured) textual file containing the daily value of PM10 for a set of city zones
  - Each line of the file has the following format

    `zoneId`<span class="hl">,</span>`date`<span class="hl">\t</span>`PM10 value (μg/m`<sup>3</sup>`)`<span class="hl">\n</span>

- Output: report for each zone the list of dates associated with a PM10 value above a specific threshold
  - Suppose to set threshold = 50 μg/m<sup>3</sup>
  - Report only the zones with at least one date with PM10 above the threshold

---

# Exercise #4 - Example

- Input file

```text
zone1,2016-01-01    20.5
zone2,2016-01-01    30.1
zone1,2016-01-02    60.2   ← > 50
zone2,2016-01-02    20.4
zone1,2016-01-03    55.5   ← > 50
zone2,2016-01-03    52.5   ← > 50
```

- Output pairs

```text
(zone1,[2016-01-03, 2016-01-02])
(zone2,[2016-01-01])
```

---

# Exercise #10

- Total count
  - Input: a collection of (structured) textual csv files containing the daily value of PM10 for a set of sensors
    - Each line of the files has the following format

      `sensorId`<span class="hl">,</span>`date`<span class="hl">,</span>`PM10 value (μg/m`<sup>3</sup>`)`<span class="hl">\n</span>

  - Output: total number of records

---

# Exercise #10 - Example

- Input file

```text
s1,2016-01-01,20.5
s2,2016-01-01,60.2
s1,2016-01-02,30.1
s2,2016-01-02,20.4
s1,2016-01-03,55.5
s2,2016-01-03,52.5
```

- Output: 6

---

# Exercise #13

- Top 1 most profitable date
  - Input: a (structured) textual csv files containing the daily income of a company
    - Each line of the files has the following format

      `date`<span class="hl">\t</span>`daily income`<span class="hl">\n</span>

  - Output:
    - Select the date and income of the top 1 most profitable date
      - In case of tie, select the first date

---

# Exercise #13 - Example

- Input file

```text
2015-11-01    1000
2015-11-02    1305
2015-12-01    500
2015-12-02    750
2016-01-01    345
2016-01-02    1145
2016-02-03    200
2016-02-04    500
```

- Output

```text
2015-11-02    1305
```
