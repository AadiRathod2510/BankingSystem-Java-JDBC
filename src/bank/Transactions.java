package bank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Transactions {
    private Connection connection;

    public Transactions(Connection connection){
        this.connection = connection;
    }

    public void addTransaction(Long senderAccount,Long receiverAccount,String type,double amount) throws SQLException {
        String query = "INSERT INTO transactions(sender_account, receiver_account, transaction_type, amount) VALUES (?, ?, ?, ?)";
        try(
                PreparedStatement preparedStatement = connection.prepareStatement(query);
                ){
            if(senderAccount == null){
                preparedStatement.setNull(1, java.sql.Types.BIGINT);
            }
            else {
                preparedStatement.setLong(1, senderAccount);
            }

            if(receiverAccount == null){
                preparedStatement.setNull(2,  java.sql.Types.BIGINT);
            }
            else {
                preparedStatement.setLong(2, receiverAccount);
            }
            preparedStatement.setString(3, type);
            preparedStatement.setDouble(4, amount);
            preparedStatement.executeUpdate();

        }
    }

    public void showTransactionHistory(long accountNumber){
        String query = "SELECT * FROM transactions WHERE sender_account = ? OR receiver_account = ? ORDER BY transaction_time DESC";
        try(
                PreparedStatement preparedStatement = connection.prepareStatement(query)
        ){
            preparedStatement.setLong(1,accountNumber);
            preparedStatement.setLong(2,accountNumber);
            try(ResultSet rs = preparedStatement.executeQuery()){
                boolean found = false;
                while(rs.next()){
                    if(!found){
                        System.out.printf("%-20s %-20s %-20s %-20s %-20s %-25s%n","Transaction Id","Type","Amount","Sender Account","Receiver Account","Time");
                    }
                    found = true;
                    int transactionId = rs.getInt("transaction_id");
                    Long senderAccount = rs.getLong("sender_account");
                    if(rs.wasNull()){
                        senderAccount = null;
                    }
                    Long receiverAccount = rs.getLong("receiver_account");
                    if(rs.wasNull()){
                        receiverAccount = null;
                    }
                    String type = rs.getString("transaction_type");
                    double amount = rs.getDouble("amount");
                    String time = rs.getTimestamp("transaction_time").toString();

                    if("Transfer".equals(type)){

                        if(senderAccount != null && senderAccount == accountNumber){
                            type = "Money Sent";
                        }
                        else if(receiverAccount != null && receiverAccount == accountNumber){
                            type = "Money Received";
                        }
                    }

                    System.out.printf("%-20d %-20s %-20.2f %-20s %-20s %-25s%n",transactionId,type,amount,senderAccount == null ? "N/A" : senderAccount,receiverAccount == null ? "N/A" : receiverAccount,time);
                }
                if(!found){
                    System.out.println("No transaction history found.");
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }
}
