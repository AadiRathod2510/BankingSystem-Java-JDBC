package bank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Account {
    private Scanner sc;
    private Connection connection;

    public Account(Scanner sc, Connection connection){
        this.sc = sc;
        this.connection = connection;
    }

    public long openAccount(int user_id){
        if(!accountExists(user_id)){
            try{
                System.out.print("Enter Initial Balance: ");
                double balance = sc.nextDouble();
                System.out.print("Enter Security PIN (Strictly 4 Digits): ");
                String securityPin = sc.next().trim();
                if(!securityPin.matches("\\d{4}")){
                    System.out.println("ERROR: Security PIN must contain exactly 4 digits.");
                    return -1;
                }
                String query = "INSERT INTO accounts(user_id, balance, security_pin) VALUES (?, ?, ?)";
                try(
                        PreparedStatement preparedStatement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)
                        ){
                    preparedStatement.setInt(1, user_id);
                    preparedStatement.setDouble(2, balance);
                    preparedStatement.setString(3, securityPin);
                    int rowsAffected = preparedStatement.executeUpdate();
                    if(rowsAffected > 0){
                        try(ResultSet rs = preparedStatement.getGeneratedKeys()){
                            System.out.println("Account created successfully!");
                            if(rs.next()) {
                                return rs.getLong(1);
                            }
                        }
                    }
                    else{
                        System.out.println("Account creation failed.");
                        return -1;
                    }
                }
                catch(SQLException e){
                    System.out.println(e.getMessage());
                    return -1;
                }
            }
            catch (InputMismatchException e){
                System.out.println("ERROR: Invalid Input");
                return -1;
            }
        }
        else {
            System.out.println("An account already exists for this user.");
            return -1;
        }
        return -1;
    }

    public long getAccountNumber(int userId){
        String query = "SELECT account_number FROM accounts WHERE user_id = ?";
        try(
                PreparedStatement preparedStatement = connection.prepareStatement(query)
                ){
            preparedStatement.setInt(1, userId);
            try(ResultSet rs = preparedStatement.executeQuery()){
                if(rs.next()){
                    return rs.getLong("account_number");
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
            return -1;
        }
        return -1;
    }

    public boolean accountExists(int userId){
        String query = "SELECT 1 FROM accounts WHERE user_id = ?";
        try(
                PreparedStatement preparedStatement = connection.prepareStatement(query);
                ){
            preparedStatement.setInt(1, userId);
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
