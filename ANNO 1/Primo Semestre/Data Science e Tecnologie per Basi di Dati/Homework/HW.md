# Punto 1: Data Warehouse Design
 
## Fatto e granularità
 
**Fatto**: NOLEGGI (solo noleggi conclusi).
 
**Granularità**: una riga della fact table = i noleggi conclusi, aggregati per:
 
- mese (mese-anno di inizio noleggio);
- tipo di utente;
- veicolo (modello) e tipo di alimentazione;
- punto vendita di partenza;
- punto vendita di arrivo.

## Schema concettuale
```mermaid
flowchart TD
    F[["NOLEGGI
    _____________________
    numNoleggi
    Fatturato 
    KmTotali
    DurataTotaleOre"]]

    F --- TU(tipo utente)
    F ---|partenza| PV(punto vendita)
    F ---|arrivo| PV
    F --- MESE(mese)
    F --- MOD(modello veicolo)
    F --- ALIM(tipo alimentazione)

    PV --> AZ(azienda)
    PV --> CIT(citta)
    CIT --> PROV(provincia)
    PROV --> REG(regione)

    MESE --> TRIM(trimestre)
    TRIM --> ANN(anno)

    MOD --> PROD(produttore)
    MOD --> TV(tipo veicolo)
```

## Schema logico
```sql
TIMEDIM(
    id_time INT NOT NULL,
    DateMonth VARCHAR(7) NOT NULL,        
    DateTrimester VARCHAR(7) NOT NULL,    
    DateYear INT NOT NULL,                
    PRIMARY KEY (id_time)
);

LOCATION(
    id_location INT NOT NULL,
    company_vat VARCHAR(128) NOT NULL,
    address VARCHAR(128) NOT NULL,
    city VARCHAR(128) NOT NULL,
    province VARCHAR(128) NOT NULL,
    region VARCHAR(128) NOT NULL,
    PRIMARY KEY (id_location)
);

VEHICLE(
    id_vehicle INT NOT NULL,
    manufacturer VARCHAR(32) NOT NULL,
    model VARCHAR(32) NOT NULL,
    vehicle_type VARCHAR(32) NOT NULL,
    PRIMARY KEY (id_vehicle)
);

JUNKDIM(
    id_junk INT NOT NULL,
    tipo_utente VARCHAR(32) NOT NULL,
    tipo_alimentazione VARCHAR(32) NOT NULL,
    PRIMARY KEY (id_junk)
);

FACTS(
    id_time INTEGER NOT NULL,
    id_vehicle INTEGER NOT NULL,
    id_location_start INTEGER NOT NULL,
    id_location_end INTEGER NOT NULL,
    id_junk INTEGER NOT NULL,
    numNoleggi INTEGER NOT NULL,
    Fatturato FLOAT NOT NULL,
    KmTotali INTEGER NOT NULL,
    DurataTotaleOre INTEGER NOT NULL,
    PRIMARY KEY (id_time, id_vehicle, id_location_start, id_location_end, id_junk),
    FOREIGN KEY (id_time) REFERENCES TIMEDIM(id_time),
    FOREIGN KEY (id_vehicle) REFERENCES VEHICLE(id_vehicle),
    FOREIGN KEY (id_location_start) REFERENCES LOCATION(id_location),
    FOREIGN KEY (id_location_end) REFERENCES LOCATION(id_location),
    FOREIGN KEY (id_junk) REFERENCES JUNKDIM(id_junk)
);
```

## Giustificazione delle scelte architetturali
 
- **Schema a stella**: le dimensioni sono piccole rispetto alla fact table, quindi la normalizzazione farebbe risparmiare poco spazio e aggiungerebbe join.
- **Granularità minima**: la fact table non scende al singolo noleggio né al singolo utente o veicolo, perché nessun KPI lo richiede. Questo riduce il numero di righe e quindi spazio e tempi di query.
- **Tempo a livello di mese**: tutti i KPI e le query chiedono al massimo il mese; il giorno aumenterebbe le righe senza beneficio.
- **Criterio per i livelli non usati dai KPI**: si mantengono i livelli nominati esplicitamente dal punto 1 del testo (punto vendita e modello), anche se nessun KPI li richiede al livello minimo.
- **Punto vendita come livello minimo di Luogo**: richiesto dal punto 1; `LOCATIONS` ha circa 500 righe, quindi il costo in spazio è trascurabile; permette sia le città (KPI 3) sia le aziende (KPI 2).
- **Junk dimension** per tipo di utente e alimentazione: 15 righe in totale, quindi una sola chiave intera nella fact table al posto di due colonne di testo, al costo di una join con una tabella minuscola.
- **Extra scartati**: nessun KPI li usa e il prezzo pagato è già comprensivo di extra e sconti.

# Punto 2: Query in SQL esteso

## a. Analisi delle percorrenze



```sql
SELECT T.DateMonth, J.tipo_alimentazione, L.region,

--1. Il numero totale di ore di noleggio.
        SUM(F.DurataTotaleOre) AS Totale_Ore_Noleggio,

--2. Il numero totale di noleggi rispetto al totale per ciascuna regione e tipo di alimentazione.
--la percentuale è rispetto al totale di tutti i mesi di tutti gli anni per (regione, alimentazione)
        SUM(F.numNoleggi) AS Noleggi,
        100 * SUM(F.numNoleggi)/ SUM(SUM(F.numNoleggi))
        OVER (PARTITION BY L.region, J.tipo_alimentazione) AS Percentuale,

--3. La media mensile dei chilometri percorsi per noleggio.
        SUM(F.KmTotali)/SUM(F.numNoleggi) AS Media_Km,

--4. Il numero cumulativo di noleggi dallʼinizio dellʼanno fino alla fine del mese considerato per la regione e tipo di alimentazione.
        SUM(SUM(F.numNoleggi))
        OVER (PARTITION BY T.DateYear, J.tipo_alimentazione, L.region
        ORDER BY T.DateMonth
        ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS Noleggi_Cumulativi_Anno,

--5. La media mobile dei chilometri percorsi calcolata sul mese corrente e sui due mesi precedenti. 
--(la media mobile è dei km totali del mese e si azzera a ogni anno, quindi a gennaio la finestra ha un solo mese.)
        AVG(SUM(F.KmTotali))
        OVER(PARTITION BY T.DateYear, J.tipo_alimentazione, L.region
        ORDER BY T.DateMonth 
        ROWS BETWEEN 2 PRECEDING AND CURRENT ROW) AS mediaMobile

FROM FACTS F, TIMEDIM T, JUNKDIM J, LOCATION L
WHERE F.id_time = T.id_time
  AND F.id_junk = J.id_junk
  AND F.id_location_start = L.id_location
GROUP BY T.DateMonth, J.tipo_alimentazione, L.region, T.DateYear;
```

## b. Analisi del fatturato delle città
```sql
SELECT T.DateTrimester, L.city, J.tipo_utente,

--1. Il numero di noleggi.
        SUM(F.numNoleggi) AS Noleggi,

--2. La percentuale del fatturato trimestrale della città rispetto al totale della regione nello stesso trimestre, per ogni tipo di utente.
        SUM(F.Fatturato) AS Fatturato,
        100 * SUM(F.Fatturato)
            / SUM(SUM(F.Fatturato)) OVER (
                PARTITION BY T.DateTrimester, L.region, J.tipo_utente) AS Percentuale_Fatturato_Regione,

--3. La posizione della città nella classifica regionale del trimestre suddivisa per tipo di utente, ordinata per fatturato decrescente.
        RANK()
        OVER(
            PARTITION BY T.DateTrimester, L.region, J.tipo_utente
            ORDER BY SUM(F.Fatturato)
            DESC) AS Classifica_Regionale

FROM FACTS F, TIMEDIM T, JUNKDIM J, LOCATION L
WHERE F.id_time = T.id_time
  AND F.id_junk = J.id_junk
  AND F.id_location_start = L.id_location
GROUP BY T.DateTrimester, L.region, L.city, J.tipo_utente;
```
# Punto 3: Viste Materializzate in Oracle
## 1
```sql
CREATE MATERIALIZED VIEW VM1
BUILD IMMEDIATE
REFRESH FAST ON COMMIT
ENABLE QUERY REWRITE 
AS

SELECT T.DateTrimester, T.DateYear, V.manufacturer, L.region, J.tipo_alimentazione,

    SUM(F.numNoleggi) AS tot_noleggi,
    SUM(F.KmTotali) AS tot_km,
    SUM(F.DurataTotaleOre) AS tot_ore,
    SUM(F.Fatturato) AS tot_fatturato

    FROM FACTS F, VEHICLE V, LOCATION L, TIMEDIM T, JUNKDIM J
    
    WHERE F.id_vehicle=V.id_vehicle
    AND F.id_location_start=L.id_location
    AND F.id_time=T.id_time
    AND F.id_junk=J.id_junk

    GROUP BY T.DateTrimester, T.DateYear, V.manufacturer, L.region, J.tipo_alimentazione;
```

### Motivazione
Una sola vista per tutte le query. VM1 è aggregata per (trimestre, anno, produttore, regione di partenza, tipo di alimentazione). Questa è la granularità più grossolana da cui le quattro query si ottengono con un ulteriore GROUP BY o con una finestra.

La vista ha perso mese, modello, tipo di veicolo, tipo di utente e punto vendita di arrivo, quindi le righe sono poche. Il loro numero è al più: trimestri * produttori * regioni * 5 alimentazioni.

Le medie (km per noleggio, fatturato medio, durata media) non sono memorizzate, si calcolano come rapporto di due somme, quindi restano corrette a qualunque livello di ri-aggregazione.
La vista ha perso mese, modello, tipo di veicolo, tipo di utente e punto vendita di arrivo, quindi le righe sono poche. Il loro numero è al più: trimestri × produttori × regioni × 5 alimentazioni.
Una sola vista occupa meno di quattro viste separate, e si mantiene aggiornata una sola volta.
Non contiene gli attributi che nessuna query richiede, che farebbero crescere le righe senza dare vantaggio.

Con REFRESH FAST ON COMMIT la vista si allinea a ogni modifica confermata sulle tabelle base. Il costo di manutenzione è contenuto, perché si aggiornano solo le righe interessate.

## 2
L’insieme minimale è {DateTrimester, manufacturer, region, tipo alimentazione}. L’attributo DateYear è escluso perché è determinato da DateTrimester.

## 3. Log delle viste materializzate

```sql
CREATE MATERIALIZED VIEW LOG ON FACTS
WITH ROWID, SEQUENCE (id_time, id_junk, id_location_start, id_vehicle, numNoleggi, KmTotali, DurataTotaleOre, Fatturato)
INCLUDING NEW VALUES;

CREATE MATERIALIZED VIEW LOG ON VEHICLE
WITH ROWID, SEQUENCE (id_vehicle, manufacturer)
INCLUDING NEW VALUES;

CREATE MATERIALIZED VIEW LOG ON LOCATION
WITH ROWID, SEQUENCE (id_location, region)
INCLUDING NEW VALUES;

CREATE MATERIALIZED VIEW LOG ON TIMEDIM
WITH ROWID, SEQUENCE (id_time, DateYear, DateTrimester)
INCLUDING NEW VALUES;

CREATE MATERIALIZED VIEW LOG ON JUNKDIM
WITH ROWID, SEQUENCE (id_junk, tipo_alimentazione)
INCLUDING NEW VALUES;
```

## 4

Per la tabella dei fatti INSERT aggiorna la vista. Le misure del nuovo record si sommano al gruppo corrispondente, oppure si crea un gruppo nuovo se non esiste.
UPDATE di id_time, id_vehicle, id_location_start, id_junk aggiorna la vista. 
UPDATE di numNoleggi, KmTotali, DurataTotaleOre, Fatturato aggiorna la vista perché cambiano i totali del gruppo.
UPDATE di id_location_end nessun effetto, la colonna non è usata dalla vista e non è nel log.
DELETE aggiorna la vista: il contributo del record viene sottratto.

Per le tabelle delle dimensioni INSERT in VEHICLE, LOCATION, TIMEDIM, JUNKDIM nessun effetto. Una riga nuova non ha ancora fatti collegati, quindi non entra nella join.
UPDATE di manufacturer (VEHICLE), region (LOCATION), DateTrimester o DateYear (TIMEDIM), tipo_alimentazione (JUNKDIM) aggiorna la vista.
UPDATE delle chiavi di join delle dimensioni aggiorna la vista (le chiavi sono nel log).
UPDATE di model, vehicle_type, address, city, province, company_vat nessun effetto. Le colonne non usate dalla vista e non presenti nei log.
DELETE non ha nessun effetto, se la riga non ha fatti collegati. Con le chiavi esterne non è possibile cancellare una riga ancora referenziata da FACTS.

# Punto 4: Aggiornamento tramite trigger

## 1

```sql
CREATE TABLE VM1 (
    DateTrimester      VARCHAR(7)   NOT NULL,
    manufacturer       VARCHAR(32)  NOT NULL,
    region             VARCHAR(128) NOT NULL,
    tipo_alimentazione VARCHAR(32)  NOT NULL,
    DateYear           INT          NOT NULL,
    tot_noleggi        INT          NOT NULL,
    tot_km             INT          NOT NULL,
    tot_fatturato      FLOAT        NOT NULL,
    tot_ore            INT          NOT NULL,
    PRIMARY KEY (DateTrimester, manufacturer, region, tipo_alimentazione)
);
```

## 2

```SQL
INSERT INTO VM1 (
    DateTrimester, DateYear, manufacturer, region, tipo_alimentazione, tot_noleggi, tot_km, tot_ore, tot_fatturato
)

SELECT T.DateTrimester, T.DateYear, V.manufacturer, L.region, J.tipo_alimentazione,

    SUM(F.numNoleggi) AS tot_noleggi,
    SUM(F.KmTotali) AS tot_km,
    SUM(F.DurataTotaleOre) AS tot_ore,
    SUM(F.Fatturato) AS tot_fatturato

    FROM FACTS F
    JOIN VEHICLE V ON F.id_vehicle=V.id_vehicle
    JOIN LOCATION L ON F.id_location_start=L.id_location
    JOIN TIMEDIM T ON F.id_time=T.id_time
    JOIN JUNKDIM J ON F.id_junk=J.id_junk

    GROUP BY T.DateTrimester, T.DateYear, V.manufacturer, L.region, J.tipo_alimentazione;
```

## 3

```sql
CREATE OR REPLACE TRIGGER VM1_TRIGGER
AFTER INSERT ON FACTS
FOR EACH ROW
DECLARE
    v_DateTrimester      VARCHAR(7);
    v_DateYear           INT;
    v_manufacturer       VARCHAR(32);
    v_region             VARCHAR(128);
    v_tipo_alimentazione VARCHAR(32);
    v_count              INT;
BEGIN
    SELECT T.DateTrimester, T.DateYear
    INTO v_DateTrimester, v_DateYear
    FROM TIMEDIM T
    WHERE T.id_time = :NEW.id_time;

    SELECT V.manufacturer
    INTO v_manufacturer
    FROM VEHICLE V
    WHERE V.id_vehicle = :NEW.id_vehicle;

    SELECT L.region
    INTO v_region
    FROM LOCATION L
    WHERE L.id_location = :NEW.id_location_start;

    SELECT J.tipo_alimentazione
    INTO v_tipo_alimentazione
    FROM JUNKDIM J
    WHERE J.id_junk = :NEW.id_junk;

    
    SELECT COUNT(*)
    INTO v_count
    FROM VM1
    WHERE DateTrimester = v_DateTrimester
      AND manufacturer = v_manufacturer
      AND region = v_region
      AND tipo_alimentazione = v_tipo_alimentazione;

    IF v_count > 0 THEN
        UPDATE VM1
        SET tot_noleggi   = tot_noleggi   + :NEW.numNoleggi,
            tot_km        = tot_km        + :NEW.KmTotali,
            tot_ore       = tot_ore       + :NEW.DurataTotaleOre,
            tot_fatturato = tot_fatturato + :NEW.Fatturato
        WHERE DateTrimester = v_DateTrimester
          AND manufacturer = v_manufacturer
          AND region = v_region
          AND tipo_alimentazione = v_tipo_alimentazione;
    ELSE
        INSERT INTO VM1 (DateTrimester, DateYear, manufacturer, region,
                         tipo_alimentazione, tot_noleggi, tot_km, tot_ore, tot_fatturato)
        VALUES (v_DateTrimester, v_DateYear, v_manufacturer, v_region,
                v_tipo_alimentazione, :NEW.numNoleggi, :NEW.KmTotali,
                :NEW.DurataTotaleOre, :NEW.Fatturato);
    END IF;
END;
```

### 4

Il trigger VM1_TRIGGER è definito AFTER INSERT ON FACTS FOR EACH ROW, quindi viene attivato soltanto dall’INSERT sulla tabella dei fatti FACTS. Scatta una volta per ogni riga inserita e ogni esecuzione somma i valori della nuova riga al gruppo corrispondente di VM1 (o crea il gruppo, se non esiste).

Scatta quando l’INSERT viene eseguito, non al COMMIT.  
UPDATE e DELETE su FACTS non lo attivano. Dopo un UPDATE o un DELETE la vista VM1 non sarebbe più allineata ai dati. Servirebbero altri trigger COME un AFTER DELETE.
Modifiche alle dimensioni (VEHICLE, LOCATION, TIMEDIM, JUNKDIM) non lo attivano. Poiché VM1 contiene gli attributi (produttore, regione, trimestre, alimentazione) e non le chiavi, la modifica di un attributo dimensionale lascerebbe VM1 non aggiornata. Servirebbero trigger sulle singole dimensioni.



