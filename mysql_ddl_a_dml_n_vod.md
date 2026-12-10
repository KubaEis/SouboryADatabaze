# MySQL: Kompletní průvodce příkazy DDL a DML

Tento dokument slouží jako přehledný návod a tahák pro práci s jazykem SQL v databázovém systému **MySQL**. Příkazy jsou rozděleny do dvou hlavních kategorií podle toho, zda pracují se **strukturou databáze (DDL)**, nebo se samotnými **daty (DML)**.

---

## Rychlý přehled

| Kategorie | Celý název | Účel | Transakce (InnoDB) |
| :--- | :--- | :--- | :--- |
| **DDL** | *Data Definition Language* | Vytváří, upravuje a maže **strukturu** (databáze, tabulky, indexy, pohledy). | **Ne** (vyvolává automatický `COMMIT`) |
| **DML** | *Data Manipulation Language* | Vkládá, čte, upravuje a maže **záznamy (řádky)** v tabulkách. | **Ano** (podporuje `COMMIT` a `ROLLBACK`) |

---

## 1. DDL – Data Definition Language (Práce se strukturou)

Příkazy DDL definují „kostru“ databáze. Každý DDL příkaz v MySQL automaticky potvrdí aktuálně otevřenou transakci (`COMMIT`), změny tedy nelze vzít zpět příkazem `ROLLBACK`.

### `CREATE` – Vytvoření objektů
Slouží k vytvoření nové databáze, tabulky, indexu nebo pohledu (view).

```sql
-- Vytvoření databáze s podporou české diakritiky a emoji
CREATE DATABASE IF NOT EXISTS obchod 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_czech_ci;

USE obchod;

-- Vytvoření tabulky
CREATE TABLE zakaznici (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    jmeno VARCHAR(50) NOT NULL,
    prijmeni VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    aktivni BOOLEAN DEFAULT TRUE,
    vytvoreno TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Vytvoření tabulky s cizím klíčem (vazba 1:N)
CREATE TABLE objednavky (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    zakaznik_id INT UNSIGNED NOT NULL,
    castka DECIMAL(10, 2) NOT NULL,
    datum_objednavky DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (zakaznik_id) REFERENCES zakaznici(id) ON DELETE CASCADE
);

-- Vytvoření indexu pro rychlejší vyhledávání
CREATE INDEX idx_prijmeni ON zakaznici(prijmeni);

-- Vytvoření pohledu (virtuální tabulky)
CREATE VIEW aktivni_zakaznici AS
SELECT id, jmeno, prijmeni, email FROM zakaznici WHERE aktivni = TRUE;
```

### `ALTER` – Úprava struktury existující tabulky
Umožňuje přidávat, měnit nebo mazat sloupce, indexy a omezení bez ztráty stávajících dat.

```sql
-- Přidání nového sloupce
ALTER TABLE zakaznici ADD COLUMN telefon VARCHAR(20) AFTER email;

-- Změna datového typu nebo omezení sloupce
ALTER TABLE zakaznici MODIFY COLUMN telefon VARCHAR(30) NOT NULL;

-- Přejmenování sloupce (MySQL 8.0+)
ALTER TABLE zakaznici RENAME COLUMN telefon TO mobil;

-- Odstranění sloupce
ALTER TABLE zakaznici DROP COLUMN mobil;

-- Přidání a odebrání indexu
ALTER TABLE zakaznici ADD INDEX idx_email (email);
ALTER TABLE zakaznici DROP INDEX idx_email;
```

### `DROP` – Nenávratné odstranění objektu
Smaže celý objekt (databázi, tabulku, index, pohled) **včetně všech uložených dat**.

```sql
-- Smazání pohledu
DROP VIEW IF EXISTS aktivni_zakaznici;

-- Smazání tabulky
DROP TABLE IF EXISTS objednavky;

-- Smazání celé databáze
DROP DATABASE IF EXISTS obchod;
```

### `TRUNCATE` – Vyprázdnění tabulky
Smaže všechny řádky v tabulce, ale **ponechá její strukturu**. Na rozdíl od `DELETE` pracuje na úrovni úložiště (smaže a znovu vytvoří datový soubor tabulky), je extrémně rychlý a **resetuje počítadlo `AUTO_INCREMENT` zpět na 1**.

```sql
TRUNCATE TABLE objednavky;
```

### `RENAME` – Přejmenování tabulky
Přejmenuje jednu nebo více tabulek najednou.

```sql
RENAME TABLE zakaznici TO klienti;
```

---

## 2. DML – Data Manipulation Language (Práce s daty)

Příkazy DML slouží k manipulaci se samotnými daty (CRUD operace: *Create, Read, Update, Delete*). V úložišti InnoDB lze tyto operace seskupovat do transakcí.

### `INSERT` – Vkládání nových záznamů
Vloží jeden nebo více řádků do tabulky.

```sql
-- Vložení jednoho záznamu
INSERT INTO zakaznici (jmeno, prijmeni, email) 
VALUES ('Jan', 'Novák', 'jan.novak@email.cz');

-- Hromadné vložení více záznamů najednou (efektivnější)
INSERT INTO zakaznici (jmeno, prijmeni, email) VALUES 
    ('Petra', 'Svobodová', 'petra.s@email.cz'),
    ('Karel', 'Dvořák', 'karel.dvorak@email.cz');

-- Vložení nebo aktualizace při duplicitním unikátním klíči (Upsert)
INSERT INTO zakaznici (id, jmeno, prijmeni, email) 
VALUES (1, 'Jan', 'Novák', 'novy.email@email.cz')
ON DUPLICATE KEY UPDATE email = VALUES(email);

-- Vložení dat z jiné tabulky
INSERT INTO archiv_zakazniku (jmeno, email)
SELECT jmeno, email FROM zakaznici WHERE aktivni = FALSE;
```

### `SELECT` – Čtení a filtrování dat
*(Pozn.: Někdy se vyčleňuje do podkategorie DQL – Data Query Language).* Slouží k získávání, filtrování, řazení a spojování dat.

```sql
-- Základní výběr s podmínkou a řazením
SELECT jmeno, prijmeni, email 
FROM zakaznici 
WHERE aktivni = TRUE AND prijmeni LIKE 'Nov%'
ORDER BY prijmeni ASC, jmeno ASC
LIMIT 10 OFFSET 0;

-- Spojení dvou tabulek (JOIN)
SELECT z.jmeno, z.prijmeni, o.castka, o.datum_objednavky
FROM zakaznici z
INNER JOIN objednavky o ON z.id = o.zakaznik_id
WHERE o.castka > 1000;

-- Agregace a seskupování dat (GROUP BY + HAVING)
SELECT zakaznik_id, COUNT(*) AS pocet_objednavek, SUM(castka) AS celkem_utraceno
FROM objednavky
GROUP BY zakaznik_id
HAVING celkem_utraceno > 5000;
```

### `UPDATE` – Úprava existujících záznamů
Změní hodnoty ve vybraných sloupcích u záznamů, které splňují podmínku `WHERE`.

```sql
-- Úprava konkrétního záznamu
UPDATE zakaznici 
SET email = 'jan.novak.2026@email.cz', aktivni = FALSE 
WHERE id = 1;

-- Hromadná úprava (např. zdražení o 10 %)
UPDATE objednavky 
SET castka = castka * 1.10 
WHERE datum_objednavky < '2026-01-01';
```
> ⚠️ **Pozor:** Pokud vynecháte klauzuli `WHERE`, příkaz `UPDATE` přepíše data u **všech řádků** v tabulce!

### `DELETE` – Mazání záznamů
Odstraní konkrétní řádky z tabulky. Struktura tabulky ani hodnota `AUTO_INCREMENT` se nemění.

```sql
-- Smazání konkrétního řádku
DELETE FROM zakaznici WHERE id = 5;

-- Smazání záznamů podle podmínky
DELETE FROM objednavky WHERE castka = 0;
```
> ⚠️ **Pozor:** Stejně jako u `UPDATE`, spuštění `DELETE FROM tabulka;` bez podmínky `WHERE` smaže **veškerá data** v tabulce.

---

## 3. Doporučené postupy (Best Practices)

1. **Testujte `UPDATE` a `DELETE` nejprve pomocí `SELECT`:** Než spustíte destruktivní příkaz, ověřte si podmínku `WHERE` (např. `SELECT * FROM zakaznici WHERE id = 5;`).
2. **Používejte transakce pro DML:** Při hromadných úpravách dat použijte transakce, abyste se mohli v případě chyby vrátit zpět:
   ```sql
   START TRANSACTION;
   UPDATE objednavky SET castka = castka - 100 WHERE zakaznik_id = 1;
   -- Zkontrolujte výsledek a poté potvrďte nebo vraťte:
   COMMIT;   -- Uloží změny natrvalo
   -- ROLLBACK; -- Vrátí data do původního stavu
   ```
3. **Vždy definujte znakovou sadu `utf8mb4`:** Starší sada `utf8` v MySQL nepodporuje všechny znaky (např. emoji a některé speciální symboly).