import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentManager {
    public static void main(String[] args) throws SQLException {
        String url = "jdbc:mysql://localhost/studenti";
        String user = "root";
        String password = "";
        List<Student> studenti = new ArrayList<>();

        try(Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();
            BufferedReader br = new BufferedReader(new FileReader("students.csv")))
        {
            createTable(conn,stmt);

            br.readLine();

            String com = "INSERT INTO students (name, age, class) VALUES (?,?,?)";
            PreparedStatement pstmt = conn.prepareStatement(com);
            while(br.readLine() != null) {
                String[] line = br.readLine().split(",");

                Student s = new Student(line[0], Integer.parseInt(line[1]), line[2]);

                studenti.add(s);

                pstmt.setString(1, line[0]);
                pstmt.setInt(2, Integer.parseInt(line[1]));
                pstmt.setString(3, line[2]);

                pstmt.execute();
            }

            String calsses = "SELECT * FROM students WHERE class = '1.A'";
            PreparedStatement pstmtClass = conn.prepareStatement(calsses);
            pstmtClass.executeQuery();
        }
        catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void createTable(Connection conn, Statement stmt) throws SQLException {
        stmt.execute("DROP TABLE IF EXISTS students");
        stmt.execute("CREATE TABLE students (name VARCHAR(100) PRIMARY KEY , age INT, class VARCHAR(50))");
    }
}
