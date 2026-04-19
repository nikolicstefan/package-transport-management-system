/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package student;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import rs.etf.sab.operations.GeneralOperations;

/**
 *
 * @author Stefan
 */
public class ns190109_GeneralOperations implements GeneralOperations {
    
    private final Connection connection = DB.getInstance().getConnection();
    
    private void eraseAdministrator() {
        String sql = """
                     DELETE
                     FROM Administrator""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_GeneralOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void eraseCity() {
        String sql = """
                     DELETE
                     FROM City""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_GeneralOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void eraseCourier() {
        String sql = """
                     DELETE
                     FROM Courier""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_GeneralOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void eraseCourierRequest() {
        String sql = """
                     DELETE
                     FROM CourierRequest""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_GeneralOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void eraseDistrict() {
        String sql = """
                     DELETE
                     FROM District""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_GeneralOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void eraseDrive() {
        String sql = """
                     DELETE
                     FROM Drive""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_GeneralOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void erasePackage() {
        String sql = """
                     DELETE
                     FROM Package""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_GeneralOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void eraseTransportOffer() {
        String sql = """
                     DELETE
                     FROM TransportOffer""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_GeneralOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void eraseUser() {
        String sql = """
                     DELETE
                     FROM [User]""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_GeneralOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void eraseVehicle() {
        String sql = """
                     DELETE
                     FROM Vehicle""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_GeneralOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public void eraseAll() {
        eraseDrive();
        eraseTransportOffer();
        eraseCourierRequest();
        erasePackage();
        eraseCourier();
        eraseAdministrator();
        eraseUser();
        eraseVehicle();
        eraseDistrict();
        eraseCity();
    }
    
}
