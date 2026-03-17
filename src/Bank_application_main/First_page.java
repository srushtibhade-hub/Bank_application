package Bank_application_main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class First_page implements ActionListener {

    JFrame jFrame;
    JLabel jLabel;
    JButton login, create_account;
    JLabel username, password;
    JTextField usernamet;
    JPasswordField passwordt;

    // JDBC variables
    Connection con;
    PreparedStatement pst;
    ResultSet rs;

    public First_page() {

        // Database connection
        connectDB();

        Font font = new Font("Arial", Font.BOLD, 30);

        jFrame = new JFrame("Bank Application");
        jFrame.setBounds(350, 70, 700, 400);
        jFrame.getContentPane().setBackground(Color.cyan);
        jFrame.setLayout(null);

        jLabel = new JLabel("Welcome to Bank Application");
        jLabel.setBounds(50, 20, 600, 30);
        jLabel.setFont(font);

        username = new JLabel("Username:-");
        username.setBounds(80, 60, 150, 30);
        username.setFont(new Font("Arial", Font.BOLD, 20));

        usernamet = new JTextField();
        usernamet.setBounds(200, 60, 200, 30);

        password = new JLabel("Password:-");
        password.setBounds(80, 120, 150, 30);
        password.setFont(new Font("Arial", Font.BOLD, 20));

        passwordt = new JPasswordField();
        passwordt.setBounds(200, 120, 200, 30);

        login = new JButton("Login");
        login.setBounds(300, 200, 100, 40);
        login.setFont(new Font("Arial", Font.BOLD, 20));

        create_account = new JButton("Register");
        create_account.setBounds(120, 200, 120, 40);
        create_account.setFont(new Font("Arial", Font.BOLD, 20));

        jFrame.add(jLabel);
        jFrame.add(username);
        jFrame.add(usernamet);
        jFrame.add(password);
        jFrame.add(passwordt);
        jFrame.add(login);
        jFrame.add(create_account);

        login.addActionListener(this);
        create_account.addActionListener(this);

        jFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        jFrame.setVisible(true);
    }

    // Connect to MySQL database
    private void connectDB() {
        try {
            String url = "jdbc:mysql://localhost:3306/bank_application"; // updated DB name
            String user = "root";
            String password = "Srushti@123";

            // Load driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver loaded successfully");

            // Establish connection
            con = DriverManager.getConnection(url, user, password);
            System.out.println("Connection established successfully");

            // Create table if not exists (full structure for future registration/login)
            String sql = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) NOT NULL UNIQUE, " +
                    "password VARCHAR(50) NOT NULL, " +
                    "email VARCHAR(50), " +
                    "phone VARCHAR(15), " +
                    "acc_no VARCHAR(20) UNIQUE, " +
                    "gender VARCHAR(10), " +
                    "balance DOUBLE DEFAULT 1000" +
                    ")";
            Statement st = con.createStatement();
            st.execute(sql);
            System.out.println("Table 'users' ready");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(jFrame, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Check login credentials
    private boolean checkLogin(String usernameInput, String passwordInput) {
        boolean result = false;
        try {
            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            pst = con.prepareStatement(sql);
            pst.setString(1, usernameInput);
            pst.setString(2, passwordInput);
            rs = pst.executeQuery();
            if (rs.next()) {
                result = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(jFrame, "Error in login!", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return result;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == login) {
            String usernameInput = usernamet.getText();
            String password_input = new String(passwordt.getPassword());
            if (usernameInput.isEmpty() || password_input.isEmpty()) {
                JOptionPane.showMessageDialog(jFrame,
                        "All fields are required!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                if (checkLogin(usernameInput, password_input)) {
                    JOptionPane.showMessageDialog(jFrame, "Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    new Login(usernameInput); // open Login page
                    jFrame.dispose(); // close current frame
                } else {
                    JOptionPane.showMessageDialog(jFrame, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        if (e.getSource() == create_account) {
            new Registration();
            jFrame.dispose();
        }
    }

    public static void main(String[] args) {
        new First_page();
    }

}
