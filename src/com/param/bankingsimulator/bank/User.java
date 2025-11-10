package com.param.bankingsimulator.bank;

import java.sql.*;
import java.util.*;
import java.util.regex.*;

public class User {

    private final Connection connection;
    private final Scanner scanner;
    private static final String BANK_CODE = "5460"; // Common prefix for all accounts

    
    public User(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    
    public void register() {
        scanner.nextLine(); // clear buffer

        System.out.println("\nPlease Enter Your Details :-");
        String fullName = getValidFullName();
        String fatherName = getValidFatherName();
        String gender = getValidGender();
        String email = getValidEmail();
        String areaPincode = getValidPincode();

     
        String formNumber = generateFormNumber();
        String accountNumber = generateAccountNumber();
        String pin = generatePin();

        
        reviewDetails(fullName, fatherName, gender, email, areaPincode);

        String confirm;
        while (true) {
            System.out.print("Do you want to change any detail? (yes/no): ");
            confirm = scanner.nextLine().trim().toLowerCase();
            if (confirm.equals("yes") || confirm.equals("no")) break;
            System.out.println("Invalid input! Please type only 'yes' or 'no'.");
        }

        if (confirm.equals("yes")) {
            int choice = getEditChoice();
            switch (choice) {
                case 1 -> fullName = getValidFullName();
                case 2 -> fatherName = getValidFatherName();
                case 3 -> gender = getValidGender();
                case 4 -> email = getValidEmail();
                case 5 -> areaPincode = getValidPincode();
                case 6 -> {
                    fullName = getValidFullName();
                    fatherName = getValidFatherName();
                    gender = getValidGender();
                    email = getValidEmail();
                    areaPincode = getValidPincode();
                }
                default -> {
                    System.out.println("No valid field selected. Proceeding with previous details.");
                    break;
                }
            }

            
            System.out.println("\n Details updated successfully!");
            
            reviewDetails(fullName, fatherName, gender, email, areaPincode);
        }


      
        saveToDatabase(formNumber, fullName, fatherName, gender, email, areaPincode, accountNumber, pin);
    }

    
    public String login() {
        scanner.nextLine(); // clear buffer

        String accountNumber;
        String pin;

       
        while (true) {
            System.out.print("\nEnter Your 16-Digit Account Number: ");
            accountNumber = scanner.nextLine().trim();

            if (accountNumber.isEmpty()) {
                System.out.println("Account Number cannot be empty!");
            } else if (!accountNumber.matches("\\d{16}")) {
                System.out.println("Account Number must contain only 16 digits!");
            } else {
                break; // valid input
            }
        }

        
        while (true) {
            System.out.print("Enter Your 4-Digit PIN: ");
            pin = scanner.nextLine().trim();

            if (pin.isEmpty()) {
                System.out.println("PIN cannot be empty!");
            } else if (!pin.matches("\\d{4}")) {
                System.out.println("PIN must be exactly 4 digits!");
            } else {
                break; // valid input
            }
        }

        
        String query = "SELECT * FROM users WHERE account_number = ? AND pin = ?";

        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, accountNumber);
            ps.setString(2, pin);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("\nLogin Successful! Welcome, " + rs.getString("holder_name") + "!");
                return accountNumber;
            } else {
                System.out.println("\nInvalid Account Number or PIN!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }



    
    private String getValidFullName() {
        return getValidName("Enter Your Full Name");
    }

    
    private String getValidFatherName() {
        return getValidName("Enter Your Father's Name");
    }

    // Shared method for both full and father name
    private String getValidName(String fieldName) {
        while (true) {
            System.out.print(fieldName + ": ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Name is required.");
                continue;
            }
            if (!name.matches("[A-Za-z ]+")) {
                System.out.println("Name must contain only letters and spaces.");
                continue;
            }
            return name;
        }
    }

   
    private String getValidGender() {
        while (true) {
            System.out.print("Select Gender (Male/Female/Other): ");
            String gender = scanner.nextLine().trim();
            if (gender.equalsIgnoreCase("Male") || gender.equalsIgnoreCase("Female") || gender.equalsIgnoreCase("Other")) {
                return capitalize(gender);
            } else {
                System.out.println("Please enter Male, Female, or Other.");
            }
        }
    }

    
    private String getValidEmail() {
        Pattern pattern = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
        while (true) {
            System.out.print("Enter Your Email: ");
            String email = scanner.nextLine().trim();
            if (email.isEmpty()) {
                System.out.println("Email is required.");
                continue;
            }
            if (!pattern.matcher(email).matches()) {
                System.out.println("Invalid email format! Email should be like this: name@gmail.com");
                continue;
            }
            return email;
        }
    }

    
    private String getValidPincode() {
        while (true) {
            System.out.print("Enter Your Area Pincode (6 digits): ");
            String pincode = scanner.nextLine().trim();
            if (!pincode.matches("\\d{6}")) {
                System.out.println("Invalid pincode! It must be exactly 6 digits.");
                continue;
            }
            return pincode;
        }
    }

    
    private void reviewDetails(String fullName, String fatherName, String gender, String email, String pincode) {
        System.out.println("\nPlease review your details:");
        System.out.println("------------------------------");
        System.out.println("Full Name     : " + fullName);
        System.out.println("Father's Name : " + fatherName);
        System.out.println("Gender        : " + gender);
        System.out.println("Email         : " + email);
        System.out.println("Area Pincode  : " + pincode);
        System.out.println("------------------------------");
    }

    private int getEditChoice() {
        int choice = -1;

        while (true) {
            System.out.println("\nWhich field do you want to edit?");
            System.out.println("1. Full Name");
            System.out.println("2. Father's Name");
            System.out.println("3. Gender");
            System.out.println("4. Email");
            System.out.println("5. Area Pincode");
            System.out.println("6. All Fields");
            System.out.print("Enter your choice (1–6): ");

            
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); 

                
                if (choice >= 1 && choice <= 6) {
                    return choice; // valid input
                } else {
                    System.out.println("Invalid choice! Please enter a number between 1 and 6.");
                }
            } else {
                System.out.println("Invalid input! Please enter only a number between 1 and 6.");
                scanner.nextLine(); 
            }
        }
    }


    
    private void saveToDatabase(String formNumber, String holderName, String fatherName, String gender,
                                String email, String areaPincode, String accountNumber, String pin) {

        String query = "INSERT INTO users(form_number, account_number, pin, holder_name, father_name, gender, email, area_pincode,balance) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, formNumber);
            ps.setString(2, accountNumber);
            ps.setString(3, pin);
            ps.setString(4, holderName);
            ps.setString(5, fatherName);
            ps.setString(6, gender);
            ps.setString(7, email);
            ps.setString(8, areaPincode);
            ps.setBigDecimal(9, new java.math.BigDecimal("0.00"));

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("\nRegistred Successfully!");
                System.out.println("---------------------------");
                System.out.println("Form Number                     : " + formNumber);
                System.out.println("Your 16 Digit Account Number is : " + accountNumber);
                System.out.println("Your 4 Digit PIN Number is      : " + pin);
                System.out.println("----------------------------");
                System.out.println("Please keep these details safe for future use.");
            } else {
                System.out.println("Registration failed! Please try again.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    private String capitalize(String word) {
        if (word == null || word.isEmpty()) return word;
        return word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
    }

    
    //Generators
    private String generateAccountNumber() {
        Random r = new Random();
        StringBuilder sb = new StringBuilder(BANK_CODE);
        for (int i = 0; i < 12; i++) sb.append(r.nextInt(10));
        return sb.toString();
    }

    private String generateFormNumber() {
        return String.valueOf(1000 + new Random().nextInt(9000));
    }

    private String generatePin() {
        return String.valueOf(1000 + new Random().nextInt(9000));
    }
}
