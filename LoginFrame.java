import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginFrame extends JFrame implements ActionListener {

    JLabel lblTitle, lblUser, lblPin;
    JTextField txtUser;
    JPasswordField txtPin;
    JButton btnLogin, btnClear;

    public LoginFrame() {

        setTitle("ATM Login");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        lblTitle = new JLabel("ATM LOGIN");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBounds(140, 20, 150, 30);

        lblUser = new JLabel("User ID:");
        lblUser.setBounds(50, 80, 100, 25);

        txtUser = new JTextField();
        txtUser.setBounds(150, 80, 150, 25);

        lblPin = new JLabel("PIN:");
        lblPin.setBounds(50, 130, 100, 25);

        txtPin = new JPasswordField();
        txtPin.setBounds(150, 130, 150, 25);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(80, 190, 100, 30);

        btnClear = new JButton("Clear");
        btnClear.setBounds(200, 190, 100, 30);

        btnLogin.addActionListener(this);
        btnClear.addActionListener(this);

        add(lblTitle);
        add(lblUser);
        add(txtUser);
        add(lblPin);
        add(txtPin);
        add(btnLogin);
        add(btnClear);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnLogin) {

            String userId = txtUser.getText();
            String pin = new String(txtPin.getPassword());

            try {
                Connection con = DBConnection.getConnection();

                String query = "SELECT * FROM users WHERE userid=? AND pin=?";
                PreparedStatement pst = con.prepareStatement(query);

                pst.setString(1, userId);
                pst.setString(2, pin);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Login Successful!");

                    dispose();

                    new DashboardFrame(userId);

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Invalid User ID or PIN!");
                }

                rs.close();
                pst.close();
                con.close();

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Database Error : " + ex.getMessage());
            }

        }

        if (e.getSource() == btnClear) {

            txtUser.setText("");
            txtPin.setText("");
        }
    }
}