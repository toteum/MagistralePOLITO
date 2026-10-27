---
marp: true
theme: default
paginate: true
---

# Exercise #8

- Total income for each month of the year and Average monthly income per year
  - Input: a (structured) textual csv files containing the daily income of a company
    - Each line of the files has the following format

      `date\tdaily income\n`
  - Output:
    - Total income for each month of the year
    - Average monthly income for each year considering only the months with a total income greater than 0

---

# Exercise #8 - Example

- Input file

```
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

```
(2015-11,2305)        (2015, 1777.5)
(2015-12, 1250)
(2016-01, 1490)       (2016,1095.0)
(2016-02, 700)
```

---

# Exercise #22

- Friends of a specific user
  - Input:
    - A textual file containing pairs of users (one pair per line)
      - Each line has the format
        - `Username1,Username2`
      - Each pair represents the fact that Username1 is friend of Username2 (and vice versa)
    - One username specified as parameter by means of the command line
  - Output:
    - The friends of the specified username stored in a textual file
      - One single line with the list of friends

---

# Exercise #22 - Example

- Input file

```
User1,User2
User1,User3
User1,User4
User2,User5
```

- Username parameter: User2
- Output file

```
User1 User5
```

---

# Exercise #23

- Potential friends of a specific user
  - Input:
    - A textual file containing pairs of users (one pair per line)
      - Each line has the format
        - `Username1,Username2`
      - Each pair represents the fact that Username1 is friend of Username2 (and vice versa)
    - One username specified as parameter by means of the command line
  - Output:
    - The potential friends of the specified username stored in a textual file
      - One single line with the list of potential friends
    - User1 is a potential friend of User2 if they have at least one friend in common

---

# Exercise #23 - Example

- Input file

```
User1,User2
User1,User3
User1,User4
User2,User3
User2,User4
User2,User5
User5,User6
```

- Username parameter: User2
- Output file

```
User1 User3 User4 User6
```
