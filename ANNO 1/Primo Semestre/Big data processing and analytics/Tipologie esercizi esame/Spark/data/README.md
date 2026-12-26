# Dataset di prova condiviso (stile esame: negozio online)

Tutti i progetti Spark leggono questi tre file (senza intestazione, come con le RDD all'esame).

- `Customers.txt`: `CID,Name,Surname,City,Country` (7 clienti; C6 non ha mai acquistato, C7 solo nel 2023)
- `Products.txt`: `PID,Name,Category` (8 prodotti; P8 / categoria Home mai acquistati)
- `Purchases.txt`: `Timestamp,CID,PID,Price` con Timestamp `YYYY/MM/DD-HH:MM:SS`; una riga = un acquisto,
  lo stesso cliente puo' comprare piu' volte lo stesso prodotto.

I dati contengono di proposito i casi trappola: pareggi sul massimo, clienti/prodotti/categorie
senza acquisti, un prodotto con lo stesso numero di acquisti in due anni (P4: 6 nel 2023 e 6 nel 2024).
