package bank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Operations {
    private Scanner sc;
    private Connection connection;
    private Transactions transactions;


    public Operations(Scanner sc, Connection connection){
        this.sc = sc;
        this.connection = connection;
        this.transactions = new Transactions(connection);
    }


    public void getBalance(long accountNumber){
        String query = "SELECT balance FROM accounts WHERE account_number = ? AND security_pin  = ?";
        System.out.print("Enter Security PIN: ");
        String securityPin = sc.next().trim();
        try(
                PreparedStatement preparedStatement = connection.prepareStatement(query)
                ){
            preparedStatement.setLong(1, accountNumber);
            preparedStatement.setString(2, securityPin);
            try(ResultSet rs = preparedStatement.executeQuery()){
                if(rs.next()){
                    double balance = rs.getDouble("balance");
                    System.out.println("Your current balance is: Rs. " + balance);
                }
                else {
                    System.out.println("Invalid Security PIN. Please try again.");
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    public void deposit(long accountNumber){
        String query = "UPDATE accounts SET balance = balance + ? WHERE account_number = ? AND security_pin  = ?";
        try{
            System.out.print("Enter Security PIN: ");
            String securityPin = sc.next().trim();
            System.out.print("Enter Amount to Deposit: ");
            double amount = sc.nextDouble();
            if(amount <= 0){
                System.out.println("ERROR: Amount must be greater than zero");
                return;
            }
            connection.setAutoCommit(false);
            try(
                    PreparedStatement preparedStatement = connection.prepareStatement(query)
            ){
                preparedStatement.setDouble(1, amount);
                preparedStatement.setLong(2, accountNumber);
                preparedStatement.setString(3, securityPin);
                int rowsAffected = preparedStatement.executeUpdate();
                System.out.print("Checking credentials");
                LoadingAnimation.loading();
                if(rowsAffected > 0){
                    transactions.addTransaction(null, accountNumber, "Self Deposit", amount);
                    System.out.println("Deposit successful! Rs. " + amount + " has been credited to your account.");
                    connection.commit();
                }
                else {
                    System.out.println("Invalid Security PIN. Please try again.");
                    connection.rollback();
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }
        }
        catch (InputMismatchException e){
            System.out.println("ERROR: Invalid Input");
            sc.nextLine();
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }
        }
        finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public void withdraw(long accountNumber){
        String withdrawQuery = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";

        try{
            System.out.print("Enter Security PIN: ");
            String securityPin = sc.next().trim();

            System.out.print("Enter Amount to Withdraw: ");
            double amount = sc.nextDouble();

            if(amount <= 0){
                System.out.println("ERROR: Amount must be greater than zero");
                return;
            }

            System.out.print("Checking credentials");
            LoadingAnimation.loading();

            double currentBalance = validateUserAndGetBalance(accountNumber, securityPin);

            if(currentBalance == -1){
                System.out.println("Invalid Security PIN. Please try again.");
                return;
            }

            if(amount > currentBalance){
                System.out.println("Insufficient balance. Please try again.");
                return;
            }

            connection.setAutoCommit(false);

            try(
                    PreparedStatement withdrawPs = connection.prepareStatement(withdrawQuery)
            ){
                withdrawPs.setDouble(1, amount);
                withdrawPs.setLong(2, accountNumber);

                int rowsAffected = withdrawPs.executeUpdate();

                if(rowsAffected > 0){
                    transactions.addTransaction(accountNumber, null, "Self Withdrawal", amount);
                    System.out.println("Withdrawal successful! Rs. " + amount + " has been debited from your account.");
                    connection.commit();
                }
                else{
                    System.out.println("Withdrawal failed.");
                    connection.rollback();
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());

            try{
                connection.rollback();
            }
            catch (SQLException ex){
                System.out.println(ex.getMessage());
            }
        }
        catch (InputMismatchException e){
            System.out.println("ERROR: Invalid Input");
            sc.nextLine();
        }
        finally {
            try{
                connection.setAutoCommit(true);
            }
            catch (SQLException e){
                System.out.println(e.getMessage());
            }
        }
    }

    public void transfer(long accountNumber){
        String debitQuery = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        String creditQuery = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try{
            System.out.print("Enter Receiver's Account Number: ");
            long receiverAccountNumber = sc.nextLong();

            if(accountNumber == receiverAccountNumber){
                System.out.println("ERROR: You cannot transfer to the same account.");
                return;
            }

            if(!accountExists(receiverAccountNumber)){
                System.out.println("Receiver's Account Number does not exist. Please try again.");
                return;
            }

            System.out.print("Enter Amount to Transfer: ");
            double amount = sc.nextDouble();

            if(amount <= 0){
                System.out.println("ERROR: Amount must be greater than zero");
                return;
            }

            System.out.print("Enter Security PIN: ");
            String securityPin = sc.next().trim();

            System.out.print("Checking credentials");
            LoadingAnimation.loading();

            double currentBalance = validateUserAndGetBalance(accountNumber, securityPin);
            if(currentBalance == -1){
                System.out.println("Invalid Security PIN. Please try again.");
                return;
            }
            if(amount > currentBalance){
                System.out.println("Insufficient balance. Please try again.");
                return;
            }
            connection.setAutoCommit(false);
            try(
                    PreparedStatement debitPs = connection.prepareStatement(debitQuery);
                    PreparedStatement creditPs = connection.prepareStatement(creditQuery)
            ){
                debitPs.setDouble(1, amount);
                debitPs.setLong(2, accountNumber);

                creditPs.setDouble(1, amount);
                creditPs.setLong(2, receiverAccountNumber);

                int rowsAffected1 = debitPs.executeUpdate();
                int rowsAffected2 = creditPs.executeUpdate();

                if(rowsAffected1 > 0 && rowsAffected2 > 0){
                    transactions.addTransaction(accountNumber, receiverAccountNumber, "Transfer", amount);
                    System.out.println("Transaction Successful!");
                    System.out.println("Rs. " + amount + " has been successfully transferred to Account No. " + receiverAccountNumber);
                    connection.commit();
                }
                else{
                    System.out.println("Transaction Failed.");
                    connection.rollback();
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
            try{
                connection.rollback();
            }
            catch (SQLException ex){
                System.out.println(ex.getMessage());
            }
        }
        catch (InputMismatchException e){
            System.out.println("ERROR: Invalid Input");
            sc.nextLine();
        }
        finally {
            try{
                connection.setAutoCommit(true);
            }
            catch (SQLException e){
                System.out.println(e.getMessage());
            }
        }
    }

    private double validateUserAndGetBalance(long accountNumber, String securityPin){
        String query = "SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ?";
        try(
                PreparedStatement preparedStatement = connection.prepareStatement(query)
        ){
            preparedStatement.setLong(1, accountNumber);
            preparedStatement.setString(2, securityPin);
            try(ResultSet rs = preparedStatement.executeQuery()){
                if(rs.next()){
                    return rs.getDouble("balance");
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return -1;
    }

    private boolean accountExists(long accountNumber){
        String query = "SELECT 1 FROM accounts WHERE account_number = ?";
        try(
                PreparedStatement preparedStatement = connection.prepareStatement(query)
        ){
            preparedStatement.setLong(1, accountNumber);
            try(ResultSet rs = preparedStatement.executeQuery()){
                return rs.next();
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return false;
    }
}
