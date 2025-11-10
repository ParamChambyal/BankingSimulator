package com.param.bankingsimulator.bank;

import java.sql.*;
import java.util.*;

public class Accounts {
    private Connection connection;
    private String accountNumber;

    public Accounts(Connection connection, String accountNumber) {
        this.connection = connection;
        this.accountNumber = accountNumber;
    }

    
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Invalid amount! Please enter a positive value.");
            return;
        }
        if (amount > 1_000_000) {
            System.out.println("Deposit limit exceeded! Maximum limit allowed is ₹1,000,000 per transaction.");
            return;
        }

        String query = "UPDATE users SET balance = balance + ? WHERE account_number = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setDouble(1, amount);
            ps.setString(2, accountNumber);
            ps.executeUpdate();

            logTransaction("Deposit", amount, "Cash deposit");
            System.out.println("✅ Successfully deposited ₹" + amount);
            showBalance();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    public void withdraw(double amount) {
        double balance = getBalance();
        if (amount <= 0) {
            System.out.println("Invalid amount!");
            return;
        }
        if (amount > balance) {
            System.out.println("Insufficient balance!");
            return;
        }

        String query = "UPDATE users SET balance = balance - ? WHERE account_number = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setDouble(1, amount);
            ps.setString(2, accountNumber);
            ps.executeUpdate();

            logTransaction("Withdraw", amount, "Cash withdrawal");
            System.out.println("✅ Withdrawn ₹" + amount);
            showBalance();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    public void transfer(String toAccount, String recipientName, double amount) {
        if (toAccount.equals(accountNumber)) {
            System.out.println("Cannot transfer to the same account!");
            return;
        }

        double balance = getBalance();
        if (amount <= 0 || amount > balance) {
            System.out.println("Insufficient balance or invalid amount!");
            return;
        }

        try {
            //name matches or not
            String verifyQuery = "SELECT holder_name FROM users WHERE account_number = ?";
            try (PreparedStatement verifyStmt = connection.prepareStatement(verifyQuery)) {
                verifyStmt.setString(1, toAccount);
                ResultSet rs = verifyStmt.executeQuery();

                if (!rs.next()) {
                    System.out.println("Recipient account not found!");
                    return;
                }

                String actualName = rs.getString("holder_name").trim();
                if (!actualName.equalsIgnoreCase(recipientName.trim())) {
                    System.out.println("Recipient name does not match!");
                    return;
                }
            }

            // transaction start from here
            connection.setAutoCommit(false);

            try (PreparedStatement ps1 = connection.prepareStatement(
                         "UPDATE users SET balance = balance - ? WHERE account_number = ?");
                 PreparedStatement ps2 = connection.prepareStatement(
                         "UPDATE users SET balance = balance + ? WHERE account_number = ?")) {

                ps1.setDouble(1, amount);
                ps1.setString(2, accountNumber);
                ps1.executeUpdate();

                ps2.setDouble(1, amount);
                ps2.setString(2, toAccount);
                ps2.executeUpdate();

                connection.commit();

                logTransaction("Transfer", amount,
                        "Transferred ₹" + amount + " to " + recipientName + " (" + toAccount + ")");
                logTransactionForReceiver(toAccount, amount,
                        "Received ₹" + amount + " from " + accountNumber);

                System.out.println("Successfully transferred ₹" + amount + " to " + recipientName + " (" + toAccount + ")");
            }

        } catch (SQLException e) {
            try {
                if (!connection.getAutoCommit()) {
                    connection.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                if (!connection.getAutoCommit()) {
                    connection.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }



    public void changePin(String newPin) {
        if (!newPin.matches("\\d{4}")) {
            System.out.println("PIN must be exactly 4 digits!");
            return;
        }

        String query = "UPDATE users SET pin = ? WHERE account_number = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, newPin);
            ps.setString(2, accountNumber);
            ps.executeUpdate();
            System.out.println("PIN Changed Successfully !");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    public void showBalance() {
        double balance = getBalance();
        System.out.println("Current Balance: ₹" + String.format("%.2f", balance));
    }

   
    private double getBalance() {
        String query = "SELECT balance FROM users WHERE account_number = ?";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("balance");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private String generateTransactionId() {
        Random random = new Random();
        return "TRSCN" + (1000000000 + random.nextInt(900000000));
    }

    private void logTransaction(String type, double amount, String desc) {
        String transactionId = "TRSCN" + System.currentTimeMillis(); // unique transaction ID
        String query = "INSERT INTO transactions (transaction_id, account_number, type, amount, description) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, transactionId);
            ps.setString(2, accountNumber);
            ps.setString(3, type);
            ps.setDouble(4, amount);
            ps.setString(5, desc);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    private void logTransactionForReceiver(String acc, double amount, String desc) {
        String transactionId = "TRSCN" + System.currentTimeMillis();
        String query = "INSERT INTO transactions (transaction_id, account_number, type, amount, description) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, transactionId);
            ps.setString(2, acc);
            ps.setString(3, "Transfer");
            ps.setDouble(4, amount);
            ps.setString(5, desc);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    
    public void viewTransactions() {
        String query = "SELECT * FROM transactions WHERE account_number = ? ORDER BY date DESC";
        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            System.out.println("\nTransaction History:");
            System.out.println("------------------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%s | %s | ₹%.2f | %s%n",
                        rs.getTimestamp("date"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("description"));
            }
            System.out.println("------------------------------------------------------------------------------------");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
