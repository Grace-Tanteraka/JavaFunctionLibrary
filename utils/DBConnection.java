package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection connect() throws Exception {
        // 1. PostgreSQL Database Name
        String database = "frameworktest"; // Change this to your actual database name
        
        // 2. Updated URL for PostgreSQL
        // Standard format: jdbc:postgresql://host:port/database
        String URL = "jdbc:postgresql://localhost:5432/" + database;
        
        // 3. Credentials (Default for Docker Postgres is usually user "postgres")
        String USER = "postgres"; 
        String PASSWORD = "postgres"; // Set this to your POSTGRES_PASSWORD

        try {
            // 4. Updated Driver Class Name for PostgreSQL
            Class.forName("org.postgresql.Driver");
            
            Connection conex = DriverManager.getConnection(URL, USER, PASSWORD);
            return conex;
        } catch (Exception e) {
            throw e;
        }
    }

    public static void main(String[] args){
        try {
            Connection test = connect();
            if(test != null) {
                System.out.println("Connection succeeded!");
            }
        } catch (Exception e) {
            System.err.println("Error occurred: " + e.getMessage());
        }
    }
}