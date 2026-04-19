/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package student;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Stefan
 */
public class DB {
    
    private static final String USERNAME = "sa";
    private static final String PASSWORD = "123";
    private static final String DATABASE = "PackageTransportSystem";
    private static final int PORT = 1433;
    private static final String SERVER = "localhost";
    
    private static final String CONNECTION_URL =
            "jdbc:sqlserver://" + SERVER + ":" + PORT +";encrypt=false;databaseName=" + DATABASE;
    
    private static DB db = null;
    private static Connection connection;
    
    private DB() {
        try {
            connection = DriverManager.getConnection(CONNECTION_URL, USERNAME, PASSWORD);
        } catch (SQLException ex) {
            Logger.getLogger(DB.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public static DB getInstance() {
        if (db == null) {
            db = new DB();
        }
        return db;
    }
    
    public Connection getConnection() {
        return connection;
    }
    
}
