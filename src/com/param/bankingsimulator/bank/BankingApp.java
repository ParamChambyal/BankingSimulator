package com.param.bankingsimulator.bank;

import com.param.bankingsimulator.dao.DBConnection;
import java.sql.Connection;
import java.util.InputMismatchException;
import java.util.Scanner;

public class BankingApp {
    public static void main(String[] args) {
        try (Connection connection = DBConnection.getCon();
             Scanner scanner = new Scanner(System.in)) {

            User user = new User(connection, scanner);
            AccountManager manager = new AccountManager(connection, scanner);

            while (true) {
                System.out.println("\n*- Welcome To Banking Simulator System -*");
                System.out.println("\nPlease Select Your Choice :");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Please Enter Your Choice: ");

                int choice;
                try {
                    choice = scanner.nextInt();
                } catch (InputMismatchException e) { 
                    System.out.println("Invalid input! Please Enter a Number Between (1–3).");
                    scanner.nextLine(); 
                    continue; 
                }

                switch (choice) {
                    case 1 -> user.register();
                    case 2 -> {
                        String acc = user.login();
                        if (acc != null) manager.startAccountSession(acc);
                    }
                    case 3 -> {
                        System.out.println("Thank you for using Banking Simulator System!");
                        return;
                    }
                    default -> System.out.println("Invalid option!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
