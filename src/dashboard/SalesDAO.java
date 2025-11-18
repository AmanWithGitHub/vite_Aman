package dashboard;

import java.sql.*;
import java.util.ArrayList;

public class SalesDAO {

    public int getTotalSales() {
        String sql = "SELECT SUM(amount) AS total FROM sales";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) return rs.getInt("total");
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public ArrayList<SalesRecord> getSalesList() {
        ArrayList<SalesRecord> list = new ArrayList<>();

        String sql = "SELECT * FROM sales ORDER BY sale_date";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new SalesRecord(
                        rs.getString("sale_date"),
                        rs.getString("product"),
                        rs.getString("category"),
                        rs.getInt("amount")
                ));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
