/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package student;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import rs.etf.sab.operations.CourierOperations;

/**
 *
 * @author Stefan
 */
public class ns190109_CourierOperations implements CourierOperations {

    private final Connection connection = DB.getInstance().getConnection();

    @Override
    public boolean insertCourier(String courierUserName, String licencePlateNumber) {
        String sql = """
                     INSERT
                     INTO Courier
                     (IdCour, IdVeh)
                     VALUES
                     ((
                        SELECT IdUser
                        FROM [User]
                        WHERE Username = ?
                     ), (
                        SELECT IdVeh
                        FROM Vehicle
                        WHERE LicencePlateNumber = ?
                     ))""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, courierUserName);
            ps.setString(2, licencePlateNumber);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CourierOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public boolean deleteCourier(String courierUserName) {
        String sql = """
                     DELETE
                     FROM Courier
                     WHERE IdCour IN (
                        SELECT IdUser
                        FROM [User]
                        WHERE Username = ?
                     )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, courierUserName);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CourierOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public List<String> getCouriersWithStatus(int statusOfCourier) {
        List<String> couriersWithStatus = new ArrayList<>();
        String sql = """
                     SELECT Username
                     FROM [User] U JOIN Courier C ON U.IdUser = C.IdCour
                     WHERE Status = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, statusOfCourier);
            try (ResultSet rs = ps.executeQuery();) {
                while (rs.next()) {
                    couriersWithStatus.add(rs.getString("Username"));
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_CourierOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CourierOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return couriersWithStatus;
    }

    @Override
    public List<String> getAllCouriers() {
        List<String> allCouriers = new ArrayList<>();
        String sql = """
                     SELECT Username
                     FROM [User] U JOIN Courier C
                     ON U.IdUser = C.IdCour
                     ORDER BY Profit DESC""";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                allCouriers.add(rs.getString("Username"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CourierOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allCouriers;
    }

    @Override
    public BigDecimal getAverageCourierProfit(int numberOfDeliveries) {
        String sql = """
                     SELECT AVG(Profit) AS AverageCourierProfit
                     FROM Courier
                     WHERE DeliveredPackagesNum >= ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, numberOfDeliveries);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    return rs.getBigDecimal("AverageCourierProfit");
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_CourierOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CourierOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }
}
