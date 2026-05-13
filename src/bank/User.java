package bank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class User {
    private  Scanner sc;
    private Connection connection;

    public User(Scanner sc, Connection connection){
        this.sc = sc;
        this.connection = connection;
    }

    public void register(){
        System.out.print("Enter First Name: ");
        String firstName = sc.nextLine().trim();
        System.out.print("Enter Last Name: ");
        String lastName = sc.nextLine().trim();
        String fullName = firstName + " " + lastName;
        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = sc.nextLine().trim();
        System.out.print("Checking credentials");
        LoadingAnimation.loading();
        if(userExists(email)) {
            System.out.println("A user with this email already exists. Please try again.");
            return;
        }
        else{
            String query = "INSERT INTO users(full_name, email, password) VALUES (?, ?, ?)";
            try(
                    PreparedStatement preparedStatement = connection.prepareStatement(query);
            )
            {
                preparedStatement.setString(1, fullName);
                preparedStatement.setString(2, email);
                preparedStatement.setString(3, password);
                int rowsAffected = preparedStatement.executeUpdate();
                if(rowsAffected > 0){
                    System.out.println("User registered successfully!");
                }
                else {
                    System.out.println("Registration Failed.");
                }
            }
            catch (SQLException e){
                System.out.println(e.getMessage());
            }
        }
    }

    public int login(){
        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter Password: ");
        String password = sc.nextLine().trim();
        System.out.print("Checking credentials");
        LoadingAnimation.loading();
        String query = "SELECT user_id FROM users WHERE email = ? AND password = ?";
        try(
                PreparedStatement preparedStatement = connection.prepareStatement(query);
                ) {
            preparedStatement.setString(1, email);
            preparedStatement.setString(2, password);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                if (rs.next()) {
                    return  rs.getInt("user_id");
                } else {
                    return -1;
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return -1;
    }

    public boolean userExists(String email){
        String query = "SELECT 1 FROM users WHERE email = ?";
        try(
                PreparedStatement preparedStatement = connection.prepareStatement(query);
                ){
            preparedStatement.setString(1, email);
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
