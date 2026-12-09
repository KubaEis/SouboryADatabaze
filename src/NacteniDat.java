import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;

public class NacteniDat {
    public static void main(String[] args) {
        String url = "jdbc:sqlite:skola.db";

        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement();
             BufferedReader br = new BufferedReader(new FileReader("students.csv"))) {

            stmt.execute("CREATE TABLE IF NOT EXISTS students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, age INTEGER, class TEXT)");

            String sql = "INSERT INTO students (name, age, class) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            br.readLine(); // přeskočení hlavičky
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                pstmt.setString(1, parts[0].trim());
                pstmt.setInt(2, Integer.parseInt(parts[1].trim()));
                pstmt.setString(3, parts[2].trim());
                pstmt.executeUpdate();
            }

            System.out.println("Studenti byli úspěšně uloženi do databáze.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}