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
import rs.etf.sab.operations.UserOperations;

/**
 *
 * @author Stefan
 */
public class ns190109_UserOperations implements UserOperations {

    private final Connection connection = DB.getInstance().getConnection();

    @Override
    public boolean insertUser(String userName, String firstName, String lastName, String password) {
        String sql = """
                     INSERT
                     INTO [User]
                     (FirstName, LastName, Username, Password)
                     VALUES
                     (?, ?, ?, ?)""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, userName);
            ps.setString(4, password);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
//            Logger.getLogger(ns190109_UserOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public int declareAdmin(String userName) {
        String sql = """
                     SELECT IdUser
                     FROM [User]
                     WHERE Username = ?""";
        int userId;
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, userName);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    userId = rs.getInt("IdUser");
                } else {
                    return 2; // failed due to lack of given user
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_UserOperations.class.getName()).log(Level.SEVERE, null, ex);
                return 2;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_UserOperations.class.getName()).log(Level.SEVERE, null, ex);
            return 2;
        }

        sql = """
              SELECT IdAdm
              FROM Administrator
              WHERE IdAdm = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    return 1; // already admin
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_UserOperations.class.getName()).log(Level.SEVERE, null, ex);
                return 2;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_UserOperations.class.getName()).log(Level.SEVERE, null, ex);
            return 2;
        }

        sql = """
              INSERT
              INTO Administrator
              (IdAdm)
              VALUES
              (?)""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, userId);
            if (ps.executeUpdate() == 1) {
                return 0; // success
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_UserOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return 2;
    }

    @Override
    public Integer getSentPackages(String... userNames) {
        Integer sentPackages = 0;
        for (String userName : userNames) {
            String sql = """
                         SELECT SentPackagesNum
                         FROM [User]
                         WHERE Username = ?""";
            try (PreparedStatement ps = connection.prepareStatement(sql);) {
                ps.setString(1, userName);
                try (ResultSet rs = ps.executeQuery();) {
                    if (rs.next()) {
                        sentPackages += rs.getInt("SentPackagesNum");
                    } else {
                        return null;
                    }
                } catch (SQLException ex) {
                    Logger.getLogger(ns190109_UserOperations.class.getName()).log(Level.SEVERE, null, ex);
                    return null;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_UserOperations.class.getName()).log(Level.SEVERE, null, ex);
                return null;
            }
        }
        return sentPackages;
    }

    @Override
    public int deleteUsers(String... userNames) {
        int deleted = 0;
        for (String userName : userNames) {
            String sql = """
                         DELETE
                         FROM [User]
                         WHERE Username = ?""";
            try (PreparedStatement ps = connection.prepareStatement(sql);) {
                ps.setString(1, userName);
                if (ps.executeUpdate() == 1) {
                    deleted++;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_UserOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return deleted;
    }

    @Override
    public List<String> getAllUsers() {
        List<String> allUsers = new ArrayList<>();
        String sql = """
                     SELECT Username
                     FROM [User]""";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                allUsers.add(rs.getString("Username"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_UserOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allUsers;
    }

}
