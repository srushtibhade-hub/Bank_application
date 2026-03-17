package Bank_application_main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

class Registration implements ActionListener {

    JFrame jFrame;
    JLabel title, username, password, conform_password, email, number, acc_no, gender;
    JTextField username_t, email_t, number_t, acc_no_t;
    JPasswordField password_t, conform_password_t;
    JRadioButton male, female, other;
    ButtonGroup genderGroup;
    JButton register;

    // JDBC variables
    Connection con;
    PreparedStatement pst;

    Registration() {

        // Connect to database
        connectDB();

        jFrame = new JFrame("Bank Registration Form");
        jFrame.setBounds(350, 70, 500, 550);
        jFrame.setLayout(null);
        jFrame.getContentPane().setBackground(Color.cyan);
        jFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        title = new JLabel("Registration Form");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setBounds(100, 20, 300, 30);

        username = new JLabel("Username:");
        username.setBounds(50, 70, 120, 25);
        username_t = new JTextField();
        username_t.setBounds(200, 70, 200, 25);
        username.setFont(new Font("arial", Font.BOLD, 16));
        username_t.setFont(new Font("arial", Font.BOLD, 18));

        password = new JLabel("Password:");
        password.setBounds(50, 110, 120, 25);
        password.setFont(new Font("arial", Font.BOLD, 16));
        password_t = new JPasswordField();
        password_t.setBounds(200, 110, 200, 25);

        conform_password = new JLabel("Confirm Password:");
        conform_password.setBounds(50, 150, 150, 25);
        conform_password.setFont(new Font("arial", Font.BOLD, 16));
        conform_password_t = new JPasswordField();
        conform_password_t.setBounds(200, 150, 200, 25);

        email = new JLabel("Email:");
        email.setBounds(50, 190, 120, 25);
        email.setFont(new Font("arial", Font.BOLD, 16));
        email_t = new JTextField();
        email_t.setBounds(200, 190, 200, 25);

        number = new JLabel("Mobile No:");
        number.setBounds(50, 230, 120, 25);
        number.setFont(new Font("arial", Font.BOLD, 16));
        number_t = new JTextField();
        number_t.setBounds(200, 230, 200, 25);

        acc_no = new JLabel("Account No:");
        acc_no.setBounds(50, 270, 120, 25);
        acc_no.setFont(new Font("arial", Font.BOLD, 16));
        acc_no_t = new JTextField();
        acc_no_t.setBounds(200, 270, 200, 25);
        acc_no_t.setEditable(false); // Account number auto-generated

        gender = new JLabel("Gender:");
        gender.setBounds(50, 310, 120, 25);
        gender.setFont(new Font("arial", Font.BOLD, 16));

        male = new JRadioButton("Male");
        male.setBounds(180, 310, 80, 25);
        male.setBackground(Color.cyan);
        male.setFont(new Font("arial", Font.BOLD, 16));

        female = new JRadioButton("Female");
        female.setBounds(260, 310, 80, 25);
        female.setBackground(Color.cyan);
        female.setFont(new Font("arial", Font.BOLD, 16));

        other = new JRadioButton("Other");
        other.setBounds(340, 310, 80, 25);
        other.setBackground(Color.cyan);
        other.setFont(new Font("arial", Font.BOLD, 16));

        genderGroup = new ButtonGroup();
        genderGroup.add(male);
        genderGroup.add(female);
        genderGroup.add(other);

        register = new JButton("Register");
        register.setBounds(140, 360, 150, 30);
        register.setFont(new Font("arial", Font.BOLD, 18));
        register.addActionListener(this);

        jFrame.add(title);
        jFrame.add(username);
        jFrame.add(username_t);
        jFrame.add(password);
        jFrame.add(password_t);
        jFrame.add(conform_password);
        jFrame.add(conform_password_t);
        jFrame.add(email);
        jFrame.add(email_t);
        jFrame.add(number);
        jFrame.add(number_t);
        jFrame.add(acc_no);
        jFrame.add(acc_no_t);
        jFrame.add(gender);
        jFrame.add(male);
        jFrame.add(female);
        jFrame.add(other);
        jFrame.add(register);

        jFrame.setVisible(true);
    }

    // Connect to MySQL database and create table if missing
    private void connectDB() {
        try {
            String url = "jdbc:mysql://localhost:3306/bank_application"; // updated DB name
            String user = "root";
            String password = "Srushti@123";

            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, password);
            System.out.println("Database connected!");

            Statement st = con.createStatement();

            // Create table with all required columns
            String createTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) NOT NULL UNIQUE, " +
                    "password VARCHAR(50) NOT NULL, " +
                    "email VARCHAR(50), " +
                    "phone VARCHAR(15), " +
                    "acc_no VARCHAR(20) UNIQUE, " +
                    "gender VARCHAR(10), " +
                    "balance DOUBLE DEFAULT 1000)";
            st.execute(createTable);

            System.out.println("Table 'users' ready with all columns!");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(jFrame, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            String user = username_t.getText();
            String pass = new String(password_t.getPassword());
            String cpass = new String(conform_password_t.getPassword());
            String mail = email_t.getText();
            String phone = number_t.getText();

            String genderSelected = "";
            if (male.isSelected()) genderSelected = "Male";
            else if (female.isSelected()) genderSelected = "Female";
            else if (other.isSelected()) genderSelected = "Other";

            if (user.isEmpty() || pass.isEmpty() || cpass.isEmpty()
                    || mail.isEmpty() || phone.isEmpty() || genderSelected.isEmpty()) {
                JOptionPane.showMessageDialog(jFrame, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!pass.equals(cpass)) {
                JOptionPane.showMessageDialog(jFrame, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Generate unique account number
            String accNo = "AC" + System.currentTimeMillis(); // unique acc number
            acc_no_t.setText(accNo);

            // Insert into database
            String sql = "INSERT INTO users (username, password, email, phone, acc_no, gender) VALUES (?, ?, ?, ?, ?, ?)";
            pst = con.prepareStatement(sql);
            pst.setString(1, user);
            pst.setString(2, pass);
            pst.setString(3, mail);
            pst.setString(4, phone);
            pst.setString(5, accNo);
            pst.setString(6, genderSelected);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(jFrame,
                    "Registration Successful!\n\n" +
                            "Username: " + user +
                            "\nEmail: " + mail +
                            "\nMobile: " + phone +
                            "\nAccount No: " + accNo +
                            "\nGender: " + genderSelected +
                            "\nInitial Balance: 1000",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            new First_page();
            jFrame.dispose();

        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(jFrame, "Username or Account No already exists!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(jFrame, "Registration failed!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new Registration();
    }
}
