package com.param.bankingsimulator.bank;

import java.sql.Connection;
import java.util.InputMismatchException;
import java.util.Scanner;

public class AccountManager {
    private Connection connection;
    private Scanner scanner;

    public AccountManager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public void startAccountSession(String accountNumber) {
        Accounts account = new Accounts(connection, accountNumber);

        while (true) {
            System.out.println("\n*- ACCOUNT MENU -*");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Check Balance");
            System.out.println("5. Change PIN");
            System.out.println("6. View Transactions");
            System.out.println("7. Logout");

            int choice = -1; // initialize invalid

            
            while (true) {
                System.out.print("Please Enter Your Choice (1–7): ");
                if (scanner.hasNextInt()) {
                    choice = scanner.nextInt();
                    scanner.nextLine(); 
                    if (choice >= 1 && choice <= 7) {
                        break; 
                    } else {
                        System.out.println("Invalid choice! Please enter a number between 1 and 7.");
                    }
                } else {
                    System.out.println("Invalid input! Please enter only a number between 1 and 7.");
                    scanner.nextLine(); 
                }
            }

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter amount to deposit: ");
                    if (scanner.hasNextDouble()) {
                        double amount = scanner.nextDouble();
                        scanner.nextLine();
                        account.deposit(amount);
                    } else {
                        System.out.println("Invalid amount! Please enter a valid number.");
                        scanner.nextLine();
                    }
                }
                case 2 -> {
                    System.out.print("Enter amount to withdraw: ");
                    if (scanner.hasNextDouble()) {
                        double amount = scanner.nextDouble();
                        scanner.nextLine();
                        account.withdraw(amount);
                    } else {
                        System.out.println("Invalid amount! Please enter a valid number.");
                        scanner.nextLine();
                    }
                }
                case 3 -> {
                    System.out.print("Enter Recipient's Full Name: ");
                    String recipientName = scanner.nextLine().trim();

                    
                    if (!recipientName.matches("^[A-Za-z ]+$")) {
                        System.out.println("Invalid name! Please enter letters and spaces only.");
                        break;
                    }

                    System.out.print("Enter Recipient 16-Digit Account Number : ");
                    String toAcc = scanner.nextLine().trim();

                    
                    if (!toAcc.matches("\\d{16}")) {
                        System.out.println("Invalid account number! It must contain exactly 16 digits.");
                        break;
                    }

                    System.out.print("Enter Amount to Transfer: ");
                    if (scanner.hasNextDouble()) {
                        double amt = scanner.nextDouble();
                        scanner.nextLine();
                        account.transfer(toAcc, recipientName, amt); // Pass both
                    } else {
                        System.out.println("Invalid amount! Please enter a valid number.");
                        scanner.nextLine();
                    }
                }

                case 4 -> account.showBalance();
                case 5 -> {
                    System.out.print("Enter new 4-digit PIN: ");
                    String newPin = scanner.nextLine().trim();
                    account.changePin(newPin);
                }
                case 6 -> account.viewTransactions();
                case 7 -> {
                    System.out.println("Logging out... See you soon :-)");
                    return;
                }
            }
        }
    }
}
