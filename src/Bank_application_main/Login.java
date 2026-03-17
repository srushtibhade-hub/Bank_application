package Bank_application_main;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Login {

    JFrame frame;
    double balance; // user's balance from DB
    String username;
    Connection con;

    public Login(String username) {
        this.username = username;

        // Connect to DB and fetch balance
        connectDB();
        fetchBalance();

        frame = new JFrame("User Dashboard");
        frame.setBounds(350, 60, 400, 400);
        frame.setLayout(null);
        frame.getContentPane().setBackground(Color.cyan);

        JLabel welcome = new JLabel("Welcome, " + username);
        welcome.setBounds(100, 20, 250, 30);
        welcome.setFont(new Font("Arial", Font.BOLD, 18));

        JButton creditBtn = new JButton("Credit amount");
        creditBtn.setBounds(130, 80, 120, 30);

        JButton withdrawBtn = new JButton("Withdraw");
        withdrawBtn.setBounds(130, 130, 120, 30);

        JButton balanceBtn = new JButton("Check Balance");
        balanceBtn.setBounds(130, 180, 120, 30);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(130, 230, 120, 30);

        creditBtn.addActionListener(e -> credit());
        withdrawBtn.addActionListener(e -> withdraw());
        balanceBtn.addActionListener(e -> showBalance());
        logoutBtn.addActionListener(e -> frame.dispose());

        frame.add(welcome);
        frame.add(creditBtn);
        frame.add(withdrawBtn);
        frame.add(balanceBtn);
        frame.add(logoutBtn);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private void connectDB() {
        try {
            String url = "jdbc:mysql://localhost:3306/bank_application";
            String user = "root";
            String password = "Srushti@123";

            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, password);
            System.out.println("Database connected!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fetchBalance() {
        try {
            String sql = "SELECT balance FROM users WHERE username=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                balance = rs.getDouble("balance");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error fetching balance!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBalance() {
        try {
            String sql = "UPDATE users SET balance=? WHERE username=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setDouble(1, balance);
            pst.setString(2, username);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error updating balance!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void credit() {
        String input = JOptionPane.showInputDialog(frame, "Enter amount to credit:");
        if (input != null) {
            double amount = Double.parseDouble(input);
            balance += amount;
            updateBalance();
            JOptionPane.showMessageDialog(frame, "Amount credited!\nBalance: " + balance);
        }
    }

    private void withdraw() {
        String input = JOptionPane.showInputDialog(frame, "Enter amount to withdraw:");
        if (input != null) {
            double amount = Double.parseDouble(input);
            if (amount <= balance) {
                balance -= amount;
                updateBalance();
                JOptionPane.showMessageDialog(frame, "Withdrawal successful!\nBalance: " + balance);
            } else {
                JOptionPane.showMessageDialog(frame, "Insufficient balance!");
            }
        }
    }

    private void showBalance() {
        JOptionPane.showMessageDialog(frame, "Current Balance: " + balance);
    }

    public static void main(String[] args) {
        new Login("srushti"); // test user
    }
}
