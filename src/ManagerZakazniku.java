import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ManagerZakazniku {
    public static int pocetSamohlasek(String text) {
        String samohlasky = "aeiouyAEIOUYáéíóúůýÁÉÍÓÚŮÝ";
        int count = 0;
        for (char c : text.toCharArray()) {
            if (samohlasky.indexOf(c) != -1) count++;
        }
        return count;
    }

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost/sqlasoubory";
        String user = "root";
        String password = "";
        List<Zakaznik> ostatni = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             BufferedReader br = new BufferedReader(new FileReader("customers.csv"))) {

            stmt.execute("DROP TABLE IF EXISTS zakaznici");
            stmt.execute("CREATE TABLE zakaznici (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "jmeno VARCHAR(100), prijmeni VARCHAR(100), mesto VARCHAR(100), zeme VARCHAR(100), email VARCHAR(150))");

            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO zakaznici (jmeno, prijmeni, mesto, zeme, email) VALUES (?, ?, ?, ?, ?)");

            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                Zakaznik z = new Zakaznik(parts);

                if (pocetSamohlasek(z.lastName) > 2) {
                    pstmt.setString(1, z.firstName);
                    pstmt.setString(2, z.lastName);
                    pstmt.setString(3, z.city);
                    pstmt.setString(4, z.country);
                    pstmt.setString(5, z.email);
                    pstmt.executeUpdate();
                } else {
                    ostatni.add(z);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}