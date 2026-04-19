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
import rs.etf.sab.operations.CityOperations;

/**
 *
 * @author Stefan
 */
public class ns190109_CityOperations implements CityOperations {

    private final Connection connection = DB.getInstance().getConnection();

    @Override
    public int insertCity(String name, String postalCode) {
        String sql = """
                     INSERT
                     INTO City
                     (Name, PostalCode)
                     VALUES
                     (?, ?)""";
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);) {
            ps.setString(1, name);
            ps.setString(2, postalCode);
            if (ps.executeUpdate() == 1) {
                try (ResultSet rs = ps.getGeneratedKeys();) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                } catch (SQLException ex) {
//                Logger.getLogger(ns190109_CityOperations.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        } catch (SQLException ex) {
//            Logger.getLogger(ns190109_CityOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return -1;
    }

    @Override
    public int deleteCity(String... names) {
        int deleted = 0;
        for (String name : names) {
            String sql = """
                         DELETE
                         FROM City
                         WHERE Name = ?""";
            try (PreparedStatement ps = connection.prepareStatement(sql);) {
                ps.setString(1, name);
                if (ps.executeUpdate() == 1) {
                    deleted++;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_CityOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return deleted;
    }

    @Override
    public boolean deleteCity(int idCity) {
        String sql = """
                     DELETE
                     FROM City
                     WHERE IdCity = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, idCity);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CityOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public List<Integer> getAllCities() {
        List<Integer> allCities = new ArrayList<>();
        String sql = """
                     SELECT IdCity
                     FROM City""";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                allCities.add(rs.getInt("IdCity"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_CityOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allCities;
    }

}
