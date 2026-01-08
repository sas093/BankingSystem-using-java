package demo;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
public class bank {
	 static Scanner sc=new Scanner(System.in);
	 public static void registeruser(Connection con) throws SQLException{
		 String query="insert into user(name,email,pin)values(?,?,?)";
		 System.out.println("Enter the name:");
		 String name=sc.next();
		 System.out.println("Enter the email:");
		 String email=sc.next();
		 System.out.println("Enter the pin:");
		 int pin=sc.nextInt();
		 PreparedStatement ps=con.prepareStatement(query);
		 ps.setString(1, name);
		 ps.setString(2,email);
		 ps.setInt(3, pin);
		 int rows=ps.executeUpdate();
		 if(rows>0) {
			 System.out.println("Resigister sucessfully");
		 }
	 }
	 public static void  CreateAccount(Connection con) throws SQLException{
		    String query = "INSERT INTO account(name,email,pin,balance) VALUES(?,?,?,?)";
		    System.out.println("Enter the name:");
		    String name=sc.next();
		    System.out.println("Enter email:");
		    String email = sc.next();
		    System.out.println("Enter the pin:");
			 int pin=sc.nextInt();
			 System.out.println("Enter the balance:");
			 int balance=sc.nextInt();
			 PreparedStatement ps=con.prepareStatement(query);
			 ps.setString(1, name);
			 ps.setString(2,email);
			 ps.setInt(3, pin);
			 ps.setInt(4, balance);
			 int rows=ps.executeUpdate();
			 if(rows>0) {
				 System.out.println("Account Created");
				 String query1="select account_num from account where email=?";
				 PreparedStatement ps1 = con.prepareStatement(query1);
				 ps1.setString(1, email);
				 ResultSet rs = ps1.executeQuery();
				 rs.next();
				 System.out.println("Account number:"+rs.getInt(1));
			 }
		 }
			 
	 public static void  loginuser(Connection con) throws SQLException{
		 String query = "SELECT * FROM user WHERE email=? AND pin=?";
	        System.out.println("Enter email:");
	        String email = sc.next();
	        System.out.println("Enter pin:");
	        int pin = sc.nextInt();
	        PreparedStatement ps = con.prepareStatement(query);
	        ps.setString(1, email);
	        ps.setInt(2, pin);
	        ResultSet rs = ps.executeQuery();
	        if (rs.next()) {
	            System.out.println("Login Successful ");
	            int choice;
	            do {
	            System.out.println("Enter choice 1.Create Account 2.Login to account 3.Logout");
	            choice=sc.nextInt();
	            switch (choice){
	            case 1:{
                    CreateAccount(con);
                    break;
	            }
                case 2:{
                   LoginAccount(con);
                    break;
                }
                case 3:{
                    System.out.println("Thank you ");
                    break;
                }
	            }
        } while (choice != 3);

    } else {
        System.out.println("passwrod or username is wrong");
    }
	 }
	 public static void LoginAccount(Connection con) throws SQLException {
		    System.out.println("Enter mailid:");
		    String email = sc.next();
		    System.out.println("Enter the pin:");
		    int pin = sc.nextInt();
		    String query = "SELECT * FROM account WHERE email=? AND pin=?";
		    PreparedStatement ps = con.prepareStatement(query);
		    ps.setString(1, email);
		    ps.setInt(2, pin);
		    ResultSet rs = ps.executeQuery();
		    if (rs.next()) {
		        System.out.println("Account Login Successful");
		        int choice;
		        do {
		            System.out.println("1.Credit 2.Debit 3.Transfer 4.Check Balance 5.Exit");
		            choice = sc.nextInt();
		            switch (choice) {
		                case 1:{
		                    Creditamount(con, email);
		                    break;
		                }
		                case 2:{
		                    debitamount(con, email);
		                    break;
		                }
		                case 3:{
		                    transferamount(con, email);
		                    break;
		                    }
		                    
		                case 4:{
		                    checkbalance(con, email);
		                    break;
		                    }
		                    
		                case 5:{
		                    System.out.println("Logged out successfully");
		                    break;
		                    }
		            }
		        } while (choice != 5);
		    } else {
		        System.out.println("Account not found");
		    }
		}

		 public static void Creditamount(Connection con, String email) throws SQLException {
			    System.out.println("Enter amount to credit:");
			    int amt = sc.nextInt();
			    String query = "UPDATE account SET balance = balance + ? WHERE email=?";
			    PreparedStatement ps = con.prepareStatement(query);
			    ps.setInt(1, amt);
			    ps.setString(2, email);
			    ps.executeUpdate();
			    System.out.println("Amount credited successfully");
			}
		 public static void debitamount(Connection con, String email) throws SQLException {
			    String q1 = "SELECT balance FROM account WHERE email=?";
			    PreparedStatement ps1 = con.prepareStatement(q1);
			    ps1.setString(1, email);
			    ResultSet rs = ps1.executeQuery();
			    if (rs.next()) {
			        int bal = rs.getInt("balance");
			        System.out.println("Enter amount to debit:");
			        int amt = sc.nextInt();
			        if (amt <= bal) {
			            String q2 = "UPDATE account SET balance = balance - ? WHERE email=?";
			            PreparedStatement ps2 = con.prepareStatement(q2);
			            ps2.setInt(1, amt);
			            ps2.setString(2, email);
			            ps2.executeUpdate();
			            System.out.println("Amount debited successfully ");
			        } else {
			            System.out.println("Insufficient balance");
			        }
			    }
			}
		 public static void transferamount(Connection con, String fromEmail) throws SQLException {
			    System.out.println("Enter receiver email:");
			    String toEmail = sc.next();
			    System.out.println("Enter transfer amount:");
			    int amount = sc.nextInt();
		        String checkSender = "SELECT balance FROM account WHERE email=?";
			    PreparedStatement ps1 = con.prepareStatement(checkSender);
			    ps1.setString(1, fromEmail);
			    ResultSet rs1 = ps1.executeQuery();
			    if (!rs1.next()) {
			        System.out.println("Sender account not found ");
			        return;
			    }
			    int senderBalance = rs1.getInt("balance");
			    if (amount > senderBalance) {
			        System.out.println("Insufficient balance ");
			        return;
			    }
			    String checkReceiver = "SELECT balance FROM account WHERE email=?";
			    PreparedStatement ps2 = con.prepareStatement(checkReceiver);
			    ps2.setString(1, toEmail);
			    ResultSet rs2 = ps2.executeQuery();
			    if (!rs2.next()) {
			        System.out.println("Receiver account not found ");
			        return;
			    }
			    String debit = "UPDATE accounts SET balance = balance - ? WHERE email=?";
			    PreparedStatement ps3 = con.prepareStatement(debit);
			    ps3.setInt(1, amount);
			    ps3.setString(2, fromEmail);
			    ps3.executeUpdate();
			    String credit = "UPDATE accounts SET balance = balance + ? WHERE email=?";
			    PreparedStatement ps4 = con.prepareStatement(credit);
			    ps4.setInt(1, amount);
			    ps4.setString(2, toEmail);
			    ps4.executeUpdate();
			    System.out.println("Transfer successful");
			}
		 public static void checkbalance(Connection con, String email) throws SQLException {
			    String query = "SELECT balance FROM account WHERE email=?";
			    PreparedStatement ps = con.prepareStatement(query);
			    ps.setString(1, email);
			    ResultSet rs = ps.executeQuery();
			    if (rs.next()) {
			        System.out.println("Current Balance: " + rs.getInt("balance"));
			    }
			}
	 public static void main(String[] args) {
		 int choice;
		 String url="jdbc:mysql://localhost:3306/bankingsystem";
			String username="root";
			String password="TIGER";
			Connection  con;
			try {
			 con=DriverManager.getConnection(url,username,password);
		 do {
		 System.out.println("Enter tha choice 1.Register 2.Login 3.Exit");
		 choice=sc.nextInt();
		 switch(choice) {
		 case 1:{
			 registeruser(con);
			 break;
		 }
		 case 2:{
			 loginuser(con);
			 break;
		 }
		 case 3:{
			 System.out.println("Thank you");
		 }
		 }
	 }while(choice!=3);

}
			catch(Exception e) {
				System.out.println(e);
			}

	 }
}

