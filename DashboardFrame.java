import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class DashboardFrame extends JFrame implements ActionListener {

    JLabel lblWelcome;
    JButton btnBalance, btnDeposit, btnWithdraw,
            btnTransfer, btnHistory, btnLogout;

    String userId;

    public DashboardFrame(String userId) {

        this.userId = userId;

        setTitle("ATM Dashboard");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        lblWelcome = new JLabel("Welcome : " + userId);
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));
        lblWelcome.setBounds(150, 20, 250, 30);

        btnBalance = new JButton("Check Balance");
        btnBalance.setBounds(150, 80, 180, 30);

        btnDeposit = new JButton("Deposit");
        btnDeposit.setBounds(150, 120, 180, 30);

        btnWithdraw = new JButton("Withdraw");
        btnWithdraw.setBounds(150, 160, 180, 30);

        btnTransfer = new JButton("Transfer");
        btnTransfer.setBounds(150, 200, 180, 30);

        btnHistory = new JButton("Transaction History");
        btnHistory.setBounds(150, 240, 180, 30);

        btnLogout = new JButton("Logout");
        btnLogout.setBounds(150, 280, 180, 30);

        btnBalance.addActionListener(this);
        btnDeposit.addActionListener(this);
        btnWithdraw.addActionListener(this);
        btnTransfer.addActionListener(this);
        btnHistory.addActionListener(this);
        btnLogout.addActionListener(this);

        add(lblWelcome);
        add(btnBalance);
        add(btnDeposit);
        add(btnWithdraw);
        add(btnTransfer);
        add(btnHistory);
        add(btnLogout);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {

        try {

            Connection con = DBConnection.getConnection();

            // CHECK BALANCE
            if (e.getSource() == btnBalance) {

                PreparedStatement pst =
                        con.prepareStatement(
                                "SELECT balance FROM users WHERE userid=?");

                pst.setString(1, userId);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Current Balance : Rs." +
                                    rs.getDouble("balance"));
                }
            }

            // DEPOSIT
            if (e.getSource() == btnDeposit) {

                String amt =
                        JOptionPane.showInputDialog(
                                "Enter Deposit Amount");

                double amount = Double.parseDouble(amt);

                PreparedStatement pst =
                        con.prepareStatement(
                                "UPDATE users SET balance = balance + ? WHERE userid=?");

                pst.setDouble(1, amount);
                pst.setString(2, userId);

                pst.executeUpdate();

                saveTransaction("Deposit", amount);

                JOptionPane.showMessageDialog(
                        this,
                        "Deposit Successful");
            }

            // WITHDRAW
            if (e.getSource() == btnWithdraw) {

                String amt =
                        JOptionPane.showInputDialog(
                                "Enter Withdraw Amount");

                double amount = Double.parseDouble(amt);

                PreparedStatement pst1 =
                        con.prepareStatement(
                                "SELECT balance FROM users WHERE userid=?");

                pst1.setString(1, userId);

                ResultSet rs = pst1.executeQuery();

                if (rs.next()) {

                    double balance = rs.getDouble("balance");

                    if (balance >= amount) {

                        PreparedStatement pst2 =
                                con.prepareStatement(
                                        "UPDATE users SET balance=balance-? WHERE userid=?");

                        pst2.setDouble(1, amount);
                        pst2.setString(2, userId);

                        pst2.executeUpdate();

                        saveTransaction("Withdraw", amount);

                        JOptionPane.showMessageDialog(
                                this,
                                "Withdraw Successful");

                    } else {

                        JOptionPane.showMessageDialog(
                                this,
                                "Insufficient Balance");
                    }
                }
            }

            // TRANSFER
            if (e.getSource() == btnTransfer) {

                String receiver =
                        JOptionPane.showInputDialog(
                                "Enter Receiver User ID");

                String amt =
                        JOptionPane.showInputDialog(
                                "Enter Amount");

                double amount = Double.parseDouble(amt);

                PreparedStatement pst1 =
                        con.prepareStatement(
                                "SELECT balance FROM users WHERE userid=?");

                pst1.setString(1, userId);

                ResultSet rs = pst1.executeQuery();

                if (rs.next()) {

                    double balance = rs.getDouble("balance");

                    if (balance >= amount) {

                        PreparedStatement pst2 =
                                con.prepareStatement(
                                        "UPDATE users SET balance=balance-? WHERE userid=?");

                        pst2.setDouble(1, amount);
                        pst2.setString(2, userId);
                        pst2.executeUpdate();

                        PreparedStatement pst3 =
                                con.prepareStatement(
                                        "UPDATE users SET balance=balance+? WHERE userid=?");

                        pst3.setDouble(1, amount);
                        pst3.setString(2, receiver);
                        pst3.executeUpdate();

                        saveTransaction("Transfer", amount);

                        JOptionPane.showMessageDialog(
                                this,
                                "Transfer Successful");
                    }
                }
            }

            // HISTORY
            if (e.getSource() == btnHistory) {

                PreparedStatement pst =
                        con.prepareStatement(
                                "SELECT * FROM transactions WHERE userid=?");

                pst.setString(1, userId);

                ResultSet rs = pst.executeQuery();

                String history = "";

                while (rs.next()) {

                    history += rs.getString("type")
                            + " - Rs."
                            + rs.getDouble("amount")
                            + "\n";
                }

                JTextArea area =
                        new JTextArea(history);

                JOptionPane.showMessageDialog(
                        this,
                        new JScrollPane(area),
                        "Transaction History",
                        JOptionPane.INFORMATION_MESSAGE);
            }

            // LOGOUT
            if (e.getSource() == btnLogout) {

                dispose();
                new LoginFrame();
            }

            con.close();

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage());
        }
    }

    private void saveTransaction(String type,
                                 double amount) {

        try {

            Connection con =
                    DBConnection.getConnection();

            PreparedStatement pst =
                    con.prepareStatement(
                            "INSERT INTO transactions(userid,type,amount) VALUES(?,?,?)");

            pst.setString(1, userId);
            pst.setString(2, type);
            pst.setDouble(3, amount);

            pst.executeUpdate();

            con.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}