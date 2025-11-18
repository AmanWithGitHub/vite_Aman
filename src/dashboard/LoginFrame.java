package dashboard;

import com.vite.dashboard.User;
import javax.swing.*;
import java.awt.*;
import java.security.MessageDigest;

public class LoginFrame extends JFrame {

    JTextField emailField;
    JPasswordField passField;

    public LoginFrame() {
        setTitle("ViteDashboard Login");
        setSize(400, 250);
        setLayout(new GridLayout(3, 2, 10, 10));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        emailField = new JTextField();
        passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");

        loginBtn.addActionListener(e -> doLogin());

        add(new JLabel("Email:"));
        add(emailField);
        add(new JLabel("Password:"));
        add(passField);
        add(new JLabel(""));
        add(loginBtn);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void doLogin() {
        try {
            String email = emailField.getText();
            String password = new String(passField.getPassword());
            String hash = sha256(password);

            UserDAO dao = new UserDAO();
            User user = dao.login(email, hash);

            if (user != null) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                new DashboardFrame(user).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // SHA-256 hashing
    public static String sha256(String str) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(str.getBytes("UTF-8"));
        StringBuilder result = new StringBuilder();
        for (byte b : hash) result.append(String.format("%02x", b));
        return result.toString();
    }
}
