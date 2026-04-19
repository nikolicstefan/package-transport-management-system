/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import rs.etf.sab.operations.CourierRequestOperation;

/**
 *
 * @author Stefan
 */
public class ns190109_CourierRequestOperation implements CourierRequestOperation {
    
    private final Connection connection = DB.getInstance().getConnection();

    @Override
    public boolean insertCourierRequest(String userName, String licencePlateNumber) {
        String sql = """
                     INSERT
                     INTO CourierRequest
                     (IdUser, IdVeh)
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
            ps.setString(1, userName);
            ps.setString(2, licencePlateNumber);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CourierRequestOperation.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public boolean deleteCourierRequest(String userName) {
        String sql = """
                     DELETE
                     FROM CourierRequest
                     WHERE IdUser IN (
                        SELECT IdUser
                        FROM [User]
                        WHERE Username = ?
                     )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, userName);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CourierRequestOperation.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public boolean changeVehicleInCourierRequest(String userName, String licencePlateNumber) {
        String sql = """
                     UPDATE CourierRequest
                     SET IdVeh = (
                        SELECT IdVeh
                        FROM Vehicle
                        WHERE LicencePlateNumber = ?
                     )
                     WHERE IdUser = (
                        SELECT IdUser
                        FROM [User]
                        WHERE Username = ?
                     )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, licencePlateNumber);
            ps.setString(2, userName);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CourierRequestOperation.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public List<String> getAllCourierRequests() {
        List<String> allCourierRequests = new ArrayList<>();
        String sql = """
                     SELECT Username
                     FROM [User]
                     WHERE IdUser IN (
                        SELECT IdUser
                        FROM CourierRequest
                     )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                allCourierRequests.add(rs.getString("Username"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CourierRequestOperation.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allCourierRequests;
    }

    @Override
    public boolean grantRequest(String userName) {
        String sql = "{ CALL SP_GrantCourierRequest (?, ?) }";
        try (CallableStatement cs = connection.prepareCall(sql);) {
            cs.setString(1, userName);
            cs.registerOutParameter(2, Types.BIT);
            cs.execute();
            return cs.getBoolean(2);
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CourierRequestOperation.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }
    
}
