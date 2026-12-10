# Java (JDBC): Kompletní průvodce příkazy DDL a DML

Tento návod ukazuje, jak v jazyce **Java** vykonávat databázové příkazy **DDL** (definice struktury) a **DML** (manipulace s daty) pomocí standardního rozhraní **JDBC** (*Java Database Connectivity*).

## Rychlý přehled metod v JDBC

V rozhraní JDBC se výběr metody odvíjí od toho, zda příkaz vrací tabulku dat (`SELECT`), nebo pouze mění strukturu či počet ovlivněných řádků:

| Kategorie | Typ SQL příkazu | Použité rozhraní | Metoda v Javě | Návratová hodnota |
| :--- | :--- | :--- | :--- | :--- |
| **DDL** | `CREATE`, `ALTER`, `DROP`, `TRUNCATE` | `Statement` | `executeUpdate(sql)` | `int` (obvykle `0`) |
| **DML (zápis)** | `INSERT`, `UPDATE`, `DELETE` | `PreparedStatement` | `executeUpdate()` | `int` (počet ovlivněných řádků) |
| **DML (čtení)** | `SELECT` | `PreparedStatement` | `executeQuery()` | `ResultSet` (výsledná tabulka dat) |

---

## 0. Připojení k databázi (Základ)

Pro práci s MySQL je potřeba mít v projektu přidanou knihovnu **MySQL Connector/J** (např. přes Maven nebo Gradle).

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbPripojeni {
    private static final String URL = "jdbc:mysql://localhost:3306/obchod?serverTimezone=UTC";
    private static final String UZIVATEL = "root";
    private static final String HESLO = "heslo";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, UZIVATEL, HESLO);
    }
}
```

---

## 1. DDL – Práce se strukturou v Javě

Příkazy DDL neberou uživatelské parametry (nelze v nich parametrizovat názvy tabulek nebo sloupců přes `?`), proto se pro ně používá běžný objekt `Statement` a metoda `executeUpdate()`.

### `CREATE`, `ALTER`, `TRUNCATE` a `DROP`

```java
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DdlPriklady {

    public static void vytvoritAUpravitStrukturu() {
        String createSql = """
            CREATE TABLE IF NOT EXISTS zakaznici (
                id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
                jmeno VARCHAR(50) NOT NULL,
                email VARCHAR(100) UNIQUE NOT NULL
            )
            """;

        String alterSql = "ALTER TABLE zakaznici ADD COLUMN aktivni BOOLEAN DEFAULT TRUE";
        String truncateSql = "TRUNCATE TABLE zakaznici";
        String dropSql = "DROP TABLE IF EXISTS zakaznici";

        // Konstrukce try-with-resources automaticky uzavře Connection i Statement
        try (Connection conn = DbPripojeni.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Vytvoření tabulky
            stmt.executeUpdate(createSql);
            System.out.println("Tabulka vytvořena.");

            // 2. Úprava struktury
            stmt.executeUpdate(alterSql);
            System.out.println("Sloupec přidán.");

            // 3. Vyprázdnění tabulky (resetuje AUTO_INCREMENT)
            stmt.executeUpdate(truncateSql);

            // 4. Smazání tabulky
            // stmt.executeUpdate(dropSql);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
```

---

## 2. DML – Práce s daty v Javě

Pro všechny DML příkazy **vždy používejte `PreparedStatement`** místo obyčejného `Statement`. Získáte tím kompletní ochranu proti útokům **SQL Injection** a automatické ošetření datových typů.

### `INSERT` – Vkládání dat (včetně získání nového ID)

```java
import java.sql.*;

public class InsertPriklad {

    public static void vlozitZakaznika(String jmeno, String email) {
        String sql = "INSERT INTO zakaznici (jmeno, email) VALUES (?, ?)";

        try (Connection conn = DbPripojeni.getConnection();
             // Statement.RETURN_GENERATED_KEYS umožní přečíst vygenerované AUTO_INCREMENT ID
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Dosazení hodnot za otazníky (indexuje se od 1!)
            pstmt.setString(1, jmeno);
            pstmt.setString(2, email);

            int ovlivneneRadky = pstmt.executeUpdate();
            System.out.println("Vloženo řádků: " + ovlivneneRadky);

            // Získání vygenerovaného ID
            try (ResultSet klice = pstmt.getGeneratedKeys()) {
                if (klice.next()) {
                    long noveId = klice.getLong(1);
                    System.out.println("Nový zákazník má ID: " + noveId);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
```

### `SELECT` – Čtení dat pomocí `ResultSet`

```java
import java.sql.*;

public class SelectPriklad {

    public static void najitAktivniZakazniky(String hledanyText) {
        String sql = "SELECT id, jmeno, email FROM zakaznici WHERE aktivni = ? AND jmeno LIKE ?";

        try (Connection conn = DbPripojeni.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setBoolean(1, true);
            pstmt.setString(2, "%" + hledanyText + "%");

            // Pro SELECT se používá executeQuery(), které vrací ResultSet
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String jmeno = rs.getString("jmeno");
                    String email = rs.getString("email");

                    System.out.printf("ID: %d | Jméno: %s | Email: %s%n", id, jmeno, email);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
```

### `UPDATE` – Úprava existujících záznamů

```java
import java.sql.*;

public class UpdatePriklad {

    public static void zmenitEmail(int idZakaznika, String novyEmail) {
        String sql = "UPDATE zakaznici SET email = ? WHERE id = ?";

        try (Connection conn = DbPripojeni.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, novyEmail);
            pstmt.setInt(2, idZakaznika);

            int upraveno = pstmt.executeUpdate();
            System.out.println("Upraveno záznamů: " + upraveno);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
```

### `DELETE` – Mazání záznamů

```java
import java.sql.*;

public class DeletePriklad {

    public static void smazatZakaznika(int idZakaznika) {
        String sql = "DELETE FROM zakaznici WHERE id = ?";

        try (Connection conn = DbPripojeni.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idZakaznika);

            int smazano = pstmt.executeUpdate();
            System.out.println("Smazáno záznamů: " + smazano);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
```

---

## 3. Pokročilé operace: Transakce a Hromadné vkládání (Batch)

### Řízení transakcí (`COMMIT` a `ROLLBACK`)

Ve výchozím stavu má JDBC zapnutý `autoCommit = true` (každý DML příkaz se ihned uloží). Pokud potřebujete provést více DML operací jako jeden celek (např. převod peněz), musíte `autoCommit` vypnout.

```java
public static void prevodCastky(int zUctu, int naUcet, double castka) {
    String odecistSql = "UPDATE ucty SET zustatek = zustatek - ? WHERE id = ?";
    String pricistSql = "UPDATE ucty SET zustatek = zustatek + ? WHERE id = ?";

    try (Connection conn = DbPripojeni.getConnection()) {
        // 1. Vypnutí automatického potvrzování
        conn.setAutoCommit(false);

        try (PreparedStatement psOdecist = conn.prepareStatement(odecistSql);
             PreparedStatement psPricist = conn.prepareStatement(pricistSql)) {

            psOdecist.setDouble(1, castka);
            psOdecist.setInt(2, zUctu);
            psOdecist.executeUpdate();

            psPricist.setDouble(1, castka);
            psPricist.setInt(2, naUcet);
            psPricist.executeUpdate();

            // 2. Vše proběhlo v pořádku -> potvrdíme transakci
            conn.commit();
            System.out.println("Převod úspěšně dokončen.");

        } catch (SQLException e) {
            // 3. Nastala chyba -> vrátíme všechny změny zpět
            conn.rollback();
            System.err.println("Chyba při převodu, změny byly vráceny (ROLLBACK).");
            throw e;
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
```

### Hromadné vkládání (`addBatch` / `executeBatch`)

Pokud vkládáte stovky či tisíce záznamů najednou, neposílejte je po jednom, ale seskupte je do dávky (*batch*).

```java
String sql = "INSERT INTO zakaznici (jmeno, email) VALUES (?, ?)";

try (Connection conn = DbPripojeni.getConnection();
     PreparedStatement pstmt = conn.prepareStatement(sql)) {

    conn.setAutoCommit(false);

    pstmt.setString(1, "Eva");
    pstmt.setString(2, "eva@email.cz");
    pstmt.addBatch(); // Přidá do dávky

    pstmt.setString(1, "Tomáš");
    pstmt.setString(2, "tomas@email.cz");
    pstmt.addBatch(); // Přidá do dávky

    int[] vysledky = pstmt.executeBatch(); // Odešle vše najednou do databáze
    conn.commit();
    System.out.println("Hromadně vloženo: " + vysledky.length);
}
```

---

## 4. Zlatá pravidla pro JDBC v Javě

1. **Vždy používejte `try-with-resources`:** Objekty `Connection`, `Statement`, `PreparedStatement` i `ResultSet` drží síťová a paměťová spojení. Jejich neuzavření vede k pádu aplikace (*Connection leak*).
2. **Nikdy nespojujte SQL řetězce pomocí `+`:** Zápis `"SELECT * FROM users WHERE name = '" + name + "'"` je kritická bezpečnostní díra (SQL Injection). Vždy používejte `?` v `PreparedStatement`.
3. **Indexování v JDBC začíná od `1`:** Na rozdíl od polí v Javě (která začínají od `0`), první otazník v `PreparedStatement` i první sloupec v `ResultSet` mají index `1`.