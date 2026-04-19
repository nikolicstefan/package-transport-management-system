/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package student;

import java.sql.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import rs.etf.sab.operations.DistrictOperations;

/**
 *
 * @author Stefan
 */
public class ns190109_DistrictOperations implements DistrictOperations {

    private final Connection connection = DB.getInstance().getConnection();

    @Override
    public int insertDistrict(String name, int cityId, int xCord, int yCord) {
        String sql = """
                     INSERT
                     INTO District
                     (Name, IdCity, XCoordinate, YCoordinate)
                     VALUES
                     (?, ?, ?, ?)""";
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);) {
            ps.setString(1, name);
            ps.setInt(2, cityId);
            ps.setInt(3, xCord);
            ps.setInt(4, yCord);
            if (ps.executeUpdate() == 1) {
                try (ResultSet rs = ps.getGeneratedKeys();) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                } catch (SQLException ex) {
                    Logger.getLogger(ns190109_DistrictOperations.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_DistrictOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return -1;
    }

    @Override
    public int deleteDistricts(String... names) {
        int deleted = 0;
        for (String name : names) {
            String sql = """
                         DELETE
                         FROM District
                         WHERE Name = ?""";
            try (PreparedStatement ps = connection.prepareStatement(sql);) {
                ps.setString(1, name);
                if (ps.executeUpdate() == 1) {
                    deleted++;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_DistrictOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return deleted;
    }

    @Override
    public boolean deleteDistrict(int idDistrict) {
        String sql = """
                     DELETE
                     FROM District
                     WHERE IdDis = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, idDistrict);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_DistrictOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public int deleteAllDistrictsFromCity(String nameOfTheCity) {
        String sql = """
                     DELETE
                     FROM District
                     WHERE IdCity IN (
                     	SELECT IdCity
                     	FROM City
                     	WHERE Name = ?
                     )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, nameOfTheCity);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_DistrictOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return 0;
    }

    @Override
    public List<Integer> getAllDistrictsFromCity(int idCity) {
        List<Integer> allDistrictsFromCity = null;
        String sql = """
                     SELECT IdDis
                     FROM District
                     WHERE IdCity = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, idCity);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    allDistrictsFromCity = new ArrayList<>();
                    do {
                        allDistrictsFromCity.add(rs.getInt("IdDis"));
                    } while (rs.next());
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_DistrictOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_DistrictOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allDistrictsFromCity;
    }

    @Override
    public List<Integer> getAllDistricts() {
        List<Integer> allDistricts = new ArrayList<>();
        String sql = """
                     SELECT IdDis
                     FROM District""";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                allDistricts.add(rs.getInt("IdDis"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_DistrictOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allDistricts;
    }

}
