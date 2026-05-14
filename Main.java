import utils.DBConnection;

public class Main {
    public static void main(String[] args) {
        try {
            DBConnection.connect();
            System.out.println("Connection successful!");
        } catch (Exception e) {
            System.err.println("Connection failed: " + e.getMessage());
        }
    }
}