package dashboard;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;

public class MockBackend {
    // seeded users with hashed password
    private static class User {
        String email;
        String passHash;
        String role;
        User(String e, String h, String r) { email = e; passHash = h; role = r; }
    }

    // tokens -> email
    private static Map<String, String> activeTokens = new ConcurrentHashMap<>();

    private static Map<String, User> users = new HashMap<>();
    private static List<SalesRecord> salesDb = new ArrayList<>();
    private static Random rand = new Random();

    static {
        // seed users (password: pass123)
        users.put("viewer@vite.co.in", new User("viewer@vite.co.in", hash("pass123"), "VIEWER"));
        users.put("analyst@vite.co.in", new User("analyst@vite.co.in", hash("pass123"), "ANALYST"));

        // seed sample sales (dates around 2025)
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            salesDb.add(new SalesRecord(sdf.parse("2025-01-05"), "Bluetooth Headset", "Electronics", 1500));
            salesDb.add(new SalesRecord(sdf.parse("2025-01-12"), "Java Programming Book", "Books", 600));
            salesDb.add(new SalesRecord(sdf.parse("2025-02-03"), "T-Shirt", "Clothing", 400));
            salesDb.add(new SalesRecord(sdf.parse("2025-02-15"), "Wireless Mouse", "Electronics", 700));
            salesDb.add(new SalesRecord(sdf.parse("2025-03-02"), "Notebook", "Books", 120));
            salesDb.add(new SalesRecord(sdf.parse("2025-03-21"), "Smart Watch", "Electronics", 4200));
            salesDb.add(new SalesRecord(sdf.parse("2025-04-05"), "Jacket", "Clothing", 2200));
            salesDb.add(new SalesRecord(sdf.parse("2025-04-18"), "Data Structures Book", "Books", 750));
            salesDb.add(new SalesRecord(sdf.parse("2025-05-09"), "USB-C Cable", "Electronics", 250));
            salesDb.add(new SalesRecord(sdf.parse("2025-06-12"), "Running Shoes", "Clothing", 3200));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static class AuthResponse {
        boolean success;
        String token;
        String role;
        AuthResponse(boolean s, String t, String r) { success = s; token = t; role = r; }
    }

    public static AuthResponse authenticate(String email, String password) {
        if (email == null || password == null) return new AuthResponse(false, null, null);
        email = email.trim().toLowerCase();
        User u = users.get(email);
        if (u == null) return new AuthResponse(false, null, null);
        if (u.passHash.equals(hash(password))) {
            String token = UUID.randomUUID().toString();
            activeTokens.put(token, email);
            return new AuthResponse(true, token, u.role);
        }
        return new AuthResponse(false, null, null);
    }

    public static void invalidateToken(String token) {
        activeTokens.remove(token);
    }

    private static boolean isTokenValid(String token) {
        return token != null && activeTokens.containsKey(token);
    }

    // Aggregates returned when dashboard loads
    public static class AuthResult {
        boolean ok;
        int totalSales;
        int totalOrders;
        int inventoryCount;
        AuthResult(boolean ok, int s, int o, int i) { this.ok = ok; totalSales = s; totalOrders = o; inventoryCount = i; }
    }

    public static AuthResult fetchDashboardAggregates(String token) {
        if (!isTokenValid(token)) return new AuthResult(false,0,0,0);
        // simple aggregates (sum all amounts)
        int ts = salesDb.stream().mapToInt(s -> s.amount).sum();
        int to = salesDb.size();
        int inv = 120 + rand.nextInt(80); // fake inventory for demo
        return new AuthResult(true, ts, to, inv);
    }

    // monthly sales map (Jan..Jun used from seeded)
    public static Map<String, Integer> fetchMonthlySales(String token, String categoryFilter) {
        Map<String, Integer> out = new LinkedHashMap<>();
        if (!isTokenValid(token)) return out;
        // months Jan-Jun
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun"};
        for (String m: months) out.put(m, 0);
        Calendar cal = Calendar.getInstance();
        for (SalesRecord r : salesDb) {
            if (categoryFilter != null && !categoryFilter.equals("All") && !r.category.equals(categoryFilter)) continue;
            cal.setTime(r.date);
            int mon = cal.get(Calendar.MONTH); // 0-based
            if (mon >= 0 && mon <= 5) {
                String key = months[mon];
                out.put(key, out.get(key) + r.amount);
            }
        }
        return out;
    }

    public static List<SalesRecord> fetchSalesRecords(String token, String categoryFilter) {
        List<SalesRecord> out = new ArrayList<>();
        if (!isTokenValid(token)) return out;
        for (SalesRecord r : salesDb) {
            if (categoryFilter != null && !categoryFilter.equals("All") && !r.category.equals(categoryFilter)) continue;
            out.add(r);
        }
        // sort descending by date
        out.sort((a,b)-> b.date.compareTo(a.date));
        return out;
    }

    // simple SHA-256 "hash"
    public static String hash(String plain) {
        if (plain == null) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(plain.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
