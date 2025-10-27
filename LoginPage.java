import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginPage extends JFrame implements ActionListener {
    JTextField usernameField;
    JPasswordField passwordField;
    JButton loginButton, resetButton;
    JLabel statusLabel;
    Connection con;

    public LoginPage() {
        setTitle("Login Page");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 2, 10, 10));

        add(new JLabel("Username:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        loginButton = new JButton("Login");
        resetButton = new JButton("Reset");
        add(loginButton);
        add(resetButton);

        statusLabel = new JLabel("", SwingConstants.CENTER);
        add(statusLabel);

        loginButton.addActionListener(this);
        resetButton.addActionListener(this);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ecommerce_new_db", "root", "dharun-07");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB Connection failed: " + e.getMessage());
        }

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            Object[] auth = authenticateUser(username, password);
            if (auth != null) {
                int userId = (int) auth[0];
                String role = (String) auth[1];

                JOptionPane.showMessageDialog(this, "Login Successful!"); 

                dispose(); // close login page

                if (role.equals("admin")) {
                    new AdminPage(con); // open admin panel
                } else { 
                    new CatalogPage(userId, con); // open catalog for customer
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!");
            }

        } else if (e.getSource() == resetButton) {
            usernameField.setText("");
            passwordField.setText("");
            statusLabel.setText("");
        }
    }

    private Object[] authenticateUser(String username, String password) {
        try {
            String query = "SELECT id, role FROM new_users WHERE uname = ? AND pwd = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("id");
                String role = rs.getString("role");
                rs.close();
                pst.close();
                return new Object[]{userId, role};
            }
            rs.close();
            pst.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        new LoginPage();
    }
}
