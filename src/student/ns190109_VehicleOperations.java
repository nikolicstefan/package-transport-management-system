/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package student;

import java.math.BigDecimal;
import java.sql.*;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import rs.etf.sab.operations.VehicleOperations;

/**
 *
 * @author Stefan
 */
public class ns190109_VehicleOperations implements VehicleOperations {

    private final Connection connection = DB.getInstance().getConnection();

    @Override
    public boolean insertVehicle(String licencePlateNumber, int fuelType, BigDecimal fuelConsumption) {
        String sql = """
                     INSERT
                     INTO Vehicle
                     (LicencePlateNumber, FuelType, FuelConsumption)
                     VALUES
                     (?, ?, ?)""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, licencePlateNumber);
            ps.setInt(2, fuelType);
            ps.setBigDecimal(3, fuelConsumption);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_VehicleOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public int deleteVehicles(String... licencePlateNumbers) {
        int deleted = 0;
        for (String licencePlateNumber : licencePlateNumbers) {
            String sql = """
                         DELETE
                         FROM Vehicle
                         WHERE LicencePlateNumber = ?""";
            try (PreparedStatement ps = connection.prepareStatement(sql);) {
                ps.setString(1, licencePlateNumber);
                if (ps.executeUpdate() == 1) {
                    deleted++;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_VehicleOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return deleted;
    }

    @Override
    public List<String> getAllVehichles() {
        List<String> allVehicles = new LinkedList<>();
        String sql = """
                     SELECT LicencePlateNumber
                     FROM Vehicle""";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                allVehicles.add(rs.getString("LicencePlateNumber"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_VehicleOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allVehicles;
    }

    @Override
    public boolean changeFuelType(String licencePlateNumber, int fuelType) {
        String sql = """
                     UPDATE Vehicle
                     SET FuelType = ?
                     WHERE LicencePlateNumber = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, fuelType);
            ps.setString(2, licencePlateNumber);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_VehicleOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public boolean changeConsumption(String licencePlateNumber, BigDecimal fuelConsumption) {
        String sql = """
                     UPDATE Vehicle
                     SET FuelConsumption = ?
                     WHERE LicencePlateNumber = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setBigDecimal(1, fuelConsumption);
            ps.setString(2, licencePlateNumber);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_VehicleOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

}
