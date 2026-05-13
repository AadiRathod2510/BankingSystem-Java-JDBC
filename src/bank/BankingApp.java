package bank;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.Scanner;

public class BankingApp {
    public static void main(String[] args) {
        final String url = System.getenv("DB_URL");
        final String user = System.getenv("DB_USER");
        final String password = System.getenv("DB_PASSWORD");
        try{
            Connection connection = DriverManager.getConnection(url,user,password);
            Scanner sc = new Scanner(System.in);
            int userId;
            long accountNumber;
            int choice;

            User objUser = new User(sc,connection);
            Account objAccount = new Account(sc,connection);
            Operations objOperation = new Operations(sc,connection);
            Transactions objTransactions = new Transactions(connection);
            try{
                System.out.println("*** Welcome to the Banking App ***");
                System.out.println();
                do{
                    System.out.println("1. Register");
                    System.out.println("2. Login");
                    System.out.println("3. Exit");
                    System.out.println();
                    System.out.print("Please select an option: ");
                    choice = sc.nextInt();
                    sc.nextLine();

                    switch (choice){
                        case 1:
                            //Register
                            objUser.register();
                            break;
                        case 2:
                            //Login
                            userId = objUser.login();
                            if(userId != -1){
                                System.out.println();
                                System.out.println("Login successful! Welcome to your dashboard.");
                                if(!objAccount.accountExists(userId)){
                                    System.out.println("1. Open a New Account");
                                    System.out.println("2. Exit");
                                    System.out.println();
                                    System.out.print("Please select an option: ");
                                    int choice2 = sc.nextInt();
                                    sc.nextLine();
                                    if(choice2 == 1){
                                        accountNumber = objAccount.openAccount(userId);
                                        System.out.println("Your Account Number is: " + accountNumber);
                                    }
                                    else if(choice2 == 2){
                                        break;
                                    }
                                    else{
                                        System.out.println("Invalid option.");
                                    }
                                }
                                accountNumber = objAccount.getAccountNumber(userId);
                                int choice3;
                                do{
                                    System.out.println();
                                    System.out.println("1. Check Balance");
                                    System.out.println("2. Deposit");
                                    System.out.println("3. Withdraw");
                                    System.out.println("4. Transfer");
                                    System.out.println("5. View Transaction History");
                                    System.out.println("6. Logout");
                                    System.out.println();
                                    System.out.print("Please select an option: ");
                                    choice3 = sc.nextInt();
                                    sc.nextLine();

                                    switch (choice3){
                                        case 1:
                                            objOperation.getBalance(accountNumber);
                                            break;
                                        case 2:
                                            objOperation.deposit(accountNumber);
                                            break;
                                        case 3:
                                            objOperation.withdraw(accountNumber);
                                            break;
                                        case 4:
                                            objOperation.transfer(accountNumber);
                                            break;
                                        case 5:
                                            objTransactions.showTransactionHistory(accountNumber);
                                            break;
                                        case 6:
                                            System.out.print("Logging out");
                                            LoadingAnimation.loading();
                                            System.out.println("You have been logged out successfully.");
                                            break;
                                        default:
                                            System.out.println("Invalid option.");
                                    }
                                    System.out.println();
                                }
                                while (choice3 != 6);
                            }
                            else{
                                System.out.println("Invalid email or password. Please try again.");
                                System.out.println();
                            }
                            break;
                        case 3:
                            System.out.print("Exiting the Application");
                            LoadingAnimation.loading();
                            System.out.println("Thank you for using the Banking App. Goodbye!");
                            break;
                        default:
                            System.out.println("Invalid option.");
                    }
                    System.out.println();
                }
                while (choice != 3);

            }
            catch (InputMismatchException e){
                System.out.println("ERROR: Invalid Input");
                sc.nextLine();
            }
            catch (Exception e){
                System.out.println(e.getMessage());
            }
            finally {
                connection.close();
                sc.close();
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }
}
