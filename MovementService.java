import java.nio.file.*;
import java.sql.*;
import java.util.*;

public class MovementService {

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:sqlite:warehouse.db"
        );
    }

    static void createTables(Connection con)
            throws SQLException {

        String stockTable = "CREATE TABLE IF NOT EXISTS stock ("
                + "sku TEXT NOT NULL, "
                + "warehouse TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL CHECK(quantity >= 0), "
                + "PRIMARY KEY(sku, warehouse))";

        String movementTable =
                "CREATE TABLE IF NOT EXISTS movements ("
                + "movement_id TEXT PRIMARY KEY, "
                + "sku TEXT NOT NULL, "
                + "direction TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL CHECK(quantity > 0), "
                + "warehouse TEXT NOT NULL)";

        try (Statement stmt = con.createStatement()) {
            stmt.execute(stockTable);
            stmt.execute(movementTable);
        }
    }

    static int importRows(Connection con, List<String> lines)
            throws Exception {

        String sql = "INSERT INTO movements "
                + "(movement_id, sku, direction, quantity, warehouse) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON CONFLICT(movement_id) DO NOTHING";

        con.setAutoCommit(false);
        int inserted = 0;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 1; i < lines.size(); i++) {

                String[] data = lines.get(i).split(",", -1);

                if (data.length != 5) {
                    throw new IllegalArgumentException(
                        "Invalid row: " + (i + 1));
                }

                int quantity = Integer.parseInt(data[3].trim());

                if (data[0].isBlank() || data[1].isBlank()
                        || data[4].isBlank() || quantity <= 0
                        || !(data[2].trim().equals("in")
                        || data[2].trim().equals("out"))) {

                    throw new IllegalArgumentException(
                        "Invalid data at row: " + (i + 1));
                }

                ps.setString(1, data[0].trim());
                ps.setString(2, data[1].trim());
                ps.setString(3, data[2].trim());
                ps.setInt(4, quantity);
                ps.setString(5, data[4].trim());

                inserted += ps.executeUpdate();
            }

            con.commit();
            return inserted;

        } catch (Exception e) {
            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(true);
        }
    }

    static int countRecords(Connection con) throws SQLException {

        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT COUNT(*) FROM movements")) {

            rs.next();
            return rs.getInt(1);
        }
    }

    static void runValidation() throws Exception {

        // Separate temporary database for testing
        try (Connection test = DriverManager.getConnection(
                "jdbc:sqlite::memory:")) {

            createTables(test);

            List<String> normal = Arrays.asList(
                "movement_id,sku,direction,quantity,warehouse",
                "TEST-001,SKU-001,in,10,WH-A"
            );

            int first = importRows(test, normal);

            System.out.println("Test 1 - Normal: "
                + (first == 1 && countRecords(test) == 1
                ? "PASS" : "FAIL"));

            int duplicate = importRows(test, normal);

            System.out.println("Test 2 - Duplicate: "
                + (duplicate == 0 && countRecords(test) == 1
                ? "PASS" : "FAIL"));

            List<String> invalid = Arrays.asList(
                "movement_id,sku,direction,quantity,warehouse",
                "TEST-002,SKU-002,in,5,WH-A",
                "TEST-003,SKU-003,out,-2,WH-A"
            );

            boolean rejected = false;

            try {
                importRows(test, invalid);
            } catch (IllegalArgumentException e) {
                rejected = true;
            }

            System.out.println("Test 3 - Rollback: "
                + (rejected && countRecords(test) == 1
                ? "PASS" : "FAIL"));
        }
    }

    public static void main(String[] args) throws Exception {

        try (Connection con = connect()) {

            createTables(con);

            System.out.println("Database connected!");
            System.out.println("Tables created!");

            List<String> lines =
                Files.readAllLines(Path.of("practice-data.csv"));

            int inserted = importRows(con, lines);

            System.out.println("Transaction committed!");
            System.out.println("Records inserted: " + inserted);
            System.out.println("Total records: " + countRecords(con));
        }

        System.out.println("\n--- Validation Tests ---");
        runValidation();
    }
}