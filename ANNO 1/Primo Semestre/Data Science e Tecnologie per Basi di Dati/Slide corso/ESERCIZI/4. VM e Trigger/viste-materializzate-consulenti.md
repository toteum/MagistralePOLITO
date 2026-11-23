---
marp: true
theme: default
paginate: true
size: 16:9
style: |
  section { font-size: 24px; }
  section pre { font-size: 15px; line-height: 1.25; }
  section table { font-size: 18px; }
  h1 { color: #1b3a6b; }
  h2 { color: #1b3a6b; }
---

# Esercizio sulle viste materializzate

Esercizio viste consulenti – Testo e Soluzione

---

## Schema logico

È dato il seguente schema relazionale di un data mart:

```
INCASSO(IdSede, IdServizio, IdCategoriaAzienda, IdTempo, #Consulenze, Incasso)
SERVIZIO(IdServizio, Servizio, TipologiaServizio)
TEMPO(IdTempo, Data, Mese, Bimestre, Trimestre, Quadrimestre, Semestre, Anno)
SEDE-CONSULENTI(IdSede, Sede, Città, Regione, AreaGeografica, #Consulenti)
AZIENDA(IdCategoriaAzienda, CategoriaAzienda, SettoreCommerciale, Nazionalità)
```

---

## Punto 1 – Testo

Dato lo schema logico precedente, considerare le seguenti query di interesse:

- **(a)** Per ogni coppia (tipologia dei servizi, semestre), visualizzare l'incasso totale e il numero totale di consulenze, effettuate dai consulenti delle sedi site in Lombardia.
- **(b)** Considerando solo le aziende italiane e tedesche, selezionare per ogni coppia (Regione delle sedi dei consulenti, Servizio), l'incasso totale e il numero di consulenze effettuate, separatamente per ogni anno.
- **(c)** Considerando solo gli incassi del 2017, 2018 e 2019, per ogni coppia (Tipologia dei servizi, nazionalità dell'azienda), visualizzare l'incasso semestrale e l'incasso semestrale medio per consulenza.

---

## Punto 1 – Testo (continua)

Considerando le informazioni precedenti, definire una vista materializzata con `CREATE MATERIALIZED VIEW`, in modo da ridurre il tempo di risposta delle query di interesse da (a) a (c) sopra riportate.

In particolare si specifichi la query SQL associata al **Blocco A** nella seguente istruzione:

```sql
CREATE MATERIALIZED VIEW ViewIncassi
BUILD IMMEDIATE
REFRESH FAST ON COMMIT
AS
    <Blocco A>
```

---

## Punto 1 – Soluzione

| | Query A | Query B | Query C |
|---|---|---|---|
| **FROM** | INCASSO, TEMPO, SERVIZIO, SEDE-CONSULENTI | INCASSO, AZIENDA, SEDE-CONSULENTI, SERVIZIO, TEMPO | INCASSO, TEMPO, AZIENDA, SERVIZIO |
| **Aggregazioni** | SUM(#Consulenze), SUM(Incasso) | SUM(#Consulenze), SUM(Incasso) | SUM(#Consulenze), SUM(Incasso) |
| **Filtri** | Regione (Lombardia) | Nazionalità (ITA, DE) | Anno (2017, 2018, 2019) |
| **GROUP BY** | Semestre, TipoServizio | Regione, Servizio, Anno | Nazionalità, TipoServizio, Semestre |

---

## Punto 1 – Soluzione: Blocco A

**Blocco A** della materialized view:

```sql
SELECT Semestre, Anno, Servizio, TipoServizio, Regione, Nazionalità,
       SUM("#Consulenze"), SUM(Incasso)
FROM INCASSO, TEMPO, SERVIZIO, SEDE-CONSULENTI, AZIENDA
WHERE <join conditions>
GROUP BY Semestre, Anno, Servizio, TipoServizio, Regione, Nazionalità
```

---

## Punto 2 – Testo

Si individui la combinazione minimale di attributi che costituisce un identificatore per la vista materializzata `ViewIncassi`.

## Punto 2 – Soluzione

**Combinazione minimale:** Servizio, Semestre, Regione, Nazionalità

---

## Punto 3 – Testo

Si ipotizzi che la vista materializzata `ViewIncassi` sia gestita senza utilizzare l'istruzione `CREATE MATERIALIZED VIEW`. La tabella derivata che realizza la vista materializzata è definita dalla seguente istruzione SQL:

```sql
CREATE TABLE ViewIncassi
(
    Servizio          VARCHAR(20),
    TipologiaServizio VARCHAR(20),
    Nazionalità       VARCHAR(20),
    Semestre          VARCHAR(20),
    Anno              VARCHAR(20),
    Regione           VARCHAR(20),
    IncassoTot        INTEGER
        CHECK (IncassoTot IS NOT NULL and IncassoTot > 0),
    NumConsulenzeTot  INTEGER
        CHECK (NumConsulenzeTot IS NOT NULL and NumConsulenzeTot > 0),
    PRIMARY KEY (Nazionalità, Semestre, Regione, Servizio)
)
```

Si scriva l'istruzione INSERT per il caricamento iniziale dei dati nella vista materializzata `ViewIncassi`, utilizzando l'istruzione `INSERT(SELECT…)`.

---

## Punto 3 – Soluzione

```sql
INSERT INTO ViewIncassi (
    Servizio, TipologiaServizio, Semestre, Anno, Regione, Nazionalità,
    IncassoTot, NumConsulenzeTot
)
SELECT Servizio, TipologiaServizio, Semestre, Anno, Regione, Nazionalità,
       SUM(Incasso), SUM(#Consulenze)
FROM AZIENDA A, SERVIZIO S, TEMPO T, INCASSO I, SEDE-CONSULENTI SC
WHERE I.IdServizio = S.IdServizio
  AND I.IdCategoriaAzienda = A.IdCategoriaAzienda
  AND I.IdTempo = T.IdTempo
  AND I.IdSede = SC.IdSede
GROUP BY Servizio, TipologiaServizio, Semestre, Anno, Regione, Nazionalità;
```

---

## Punto 4 – Testo

Si ipotizzi che la gestione dell'aggiornamento della vista materializzata sia svolta mediante trigger.

Si scriva il trigger per propagare le modifiche alla vista materializzata `ViewIncassi` in caso di **inserimento di un nuovo record** nella tabella dei fatti `INCASSO`.

---

## Punto 4 – Soluzione (1/3)

```sql
CREATE OR REPLACE TRIGGER Trigger_IncassiMV
AFTER INSERT ON INCASSO
FOR EACH ROW
DECLARE
    VarServizio, VarTipologiaServizio VARCHAR(10),
    Regione VARCHAR(10);
    Nazionalità VARCHAR(10);
    Semestre VARCHAR(10);
    Anno DATE;
    N INTEGER;

BEGIN
    -- Popoliamo ciascuna variabile perché :NEW è un record di INCASSI:
    -- contiene soltanto le primary KEYs
    SELECT Servizio, TipologiaServizio
    INTO VarServizio, VarTipoServizio
    FROM SERVIZIO
    WHERE IdServizio = :NEW.IdServizio;

    SELECT Nazionalità
    INTO VarNazionalità
    FROM AZIENDA
    WHERE I.IdCategoriaAzienda = :NEW.IdCategoriaAzienda;
```

---

## Punto 4 – Soluzione (2/3)

```sql
    SELECT Regione
    INTO Var_Regione
    FROM SEDE-CONSULENTI
    WHERE I.IdSede= :NEW.IdSede;

    SELECT Semestre, Anno
    INTO VarSemestre, VarAnno
    FROM TEMPO
    WHERE IdTempo = :NEW.IdTempo

    SELECT COUNT(*)
    INTO N
    FROM ViewIncassi
    WHERE Nazionalità = VarNazionalita AND Semestre = VarSemestre
      AND Regione = VarRegione AND Servizio = VarServizio;

    -- N può essere 0 o 1 per ogni riga
    -- 1 significa che esiste un record della VM che va aggiornato
    -- 0 significa che si può inserire un nuovo record con i campi di :NEW
```

---

## Punto 4 – Soluzione (3/3)

```sql
    IF N>0 THEN
        UPDATE ViewIncassi
        SET IncassoTot = IncassoTot + :NEW Incasso,
            #Consulenze = #Consulenze + :NEW #Consulenze,
        WHERE Nazionalità = VarNazionalita AND Semestre = VarSemestre
          AND Regione = VarRegione AND Servizio = VarServizio;
    ELSE
        INSERT INTO ViewIncassi(...)
        VALUES (
            VarServizio,
            VarTipologia,
            VarNazionalita,
            VarSemestre,
            VarAnno,
            VarRegione,
            :NEW.Incasso,
            :NEW."#Consulenze"
        );
    END IF;
END;
```

---

## Punto 5 – Testo

Si ipotizzi che la gestione dell'aggiornamento della vista materializzata sia svolta mediante trigger.

Si scriva il trigger per propagare l'aggiornamento (considerando la modalità di gestione del tempo di **tipo 1**) del valore dell'attributo `TipologiaServizio` della tabella `SERVIZIO` alla vista materializzata `ViewIncassi`.

---

## Punto 5 – Soluzione

> **Hint:** Gestione del tempo di tipo 1 assume un replacing della dimensione anche retroattivo

```sql
-- In questo caso non è necessario calcolare il numero N di variazioni,
-- il trigger parte solo quando N > 0
CREATE OR REPLACE TRIGGER Trigger_IncassiMV_UPD
AFTER UPDATE OF TipologiaServizio ON SERVIZIO
FOR EACH ROW
BEGIN
    UPDATE ViewIncasso
    SET TipologiaServizio = :NEW.TipologiaServizio
    WHERE TipologiaServizio = :OLD TipologiaServizio
END;
```

---

## Punto 6 – Testo

La vista materializzata VM1 è creata con la seguente istruzione SQL:

```sql
CREATE MATERIALIZED VIEW
BUILD IMMEDIATE
REFRESH FAST ON DEMAND
ENABLE QUERY REWRITE
AS
    <Blocco A>
```

Per la definizione del Blocco A, si veda il punto 1.

Scrivere le istruzioni che definiscono i `MATERIALIZED VIEW LOG` in Oracle necessari per l'aggiornamento automatico FAST della vista materializzata `ViewIncassi`. Si indichino ***tutti e soli*** i log necessari e all'interno di ogni definizione di log ***tutti e soli*** gli attributi necessari.

---

## Punto 6 – Soluzione (1/2)

```sql
CREATE MATERIALIZED VIEW LOG ON INCASSO
WITH ROWID, SEQUENCE (
    IdServizio, IdCategoriaAzienda, IdSede, IdTempo,
    Incasso, "#Consulenze"
)
INCLUDING NEW VALUES;

CREATE MATERIALIZED VIEW LOG ON SERVIZIO
WITH ROWID, SEQUENCE (
    IdServizio, Servizio, TipoServizio,
)
INCLUDING NEW VALUES;

CREATE MATERIALIZED VIEW LOG ON TEMPO
WITH ROWID, SEQUENCE (
    IdTempo, Semestre, Anno
)
INCLUDING NEW VALUES;
```

---

## Punto 6 – Soluzione (2/2)

```sql
CREATE MATERIALIZED VIEW LOG ON SEDE-CONSULENTI
WITH ROWID, SEQUENCE (
    IdSede, Regione
)
INCLUDING NEW VALUES;

CREATE MATERIALIZED VIEW LOG ON AZIENDA
WITH ROWID, SEQUENCE (
    IdCategoriaAzienda, Nazionalità
)
INCLUDING NEW VALUES;
```
