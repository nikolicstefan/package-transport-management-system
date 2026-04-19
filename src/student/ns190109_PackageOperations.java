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
import rs.etf.sab.operations.PackageOperations;

/**
 *
 * @author Stefan
 */
public class ns190109_PackageOperations implements PackageOperations {

    private final Connection connection = DB.getInstance().getConnection();

    public static class ns190109_Pair<A, B> implements Pair<A, B> {

        private final A firstParam;
        private final B secondParam;

        public ns190109_Pair(A firstParam, B secondParam) {
            this.firstParam = firstParam;
            this.secondParam = secondParam;
        }

        @Override
        public A getFirstParam() {
            return firstParam;
        }

        @Override
        public B getSecondParam() {
            return secondParam;
        }

    }

    @Override
    public int insertPackage(int districtFrom, int districtTo, String userName, int packageType, BigDecimal weight) {
        String sql = """
                     INSERT
                     INTO Package
                     (IdUser, IdDisFrom, IdDisTo, PackageType, PackageWeight)
                     VALUES
                     ((
                     	SELECT IdUser
                     	FROM [User]
                     	WHERE Username = ?
                     ), ?, ?, ?, ?)""";
        int packageId = -1;
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);) {
            ps.setString(1, userName);
            ps.setInt(2, districtFrom);
            ps.setInt(3, districtTo);
            ps.setInt(4, packageType);
            ps.setBigDecimal(5, weight);
            if (ps.executeUpdate() == 1) {
                try (ResultSet rs = ps.getGeneratedKeys();) {
                    if (rs.next()) {
                        packageId = rs.getInt(1);
                    }
                } catch (SQLException ex) {
                    Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
                    return -1;
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return -1;
        }

        sql = """
              UPDATE [User]
              SET SentPackagesNum = SentPackagesNum + 1
              WHERE Username = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, userName);
            if (ps.executeUpdate() == 1) {
                return packageId;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return -1;
    }

    private static final double PRICE_PERCENTAGE_LOWER = 8.0;
    private static final double PRICE_PERCENTAGE_UPPER = 12.0;

    private int getCourierStatus(String courierUserName) {
        String sql = """
                     SELECT Status
                     FROM Courier
                     WHERE IdCour = (
                     	SELECT IdCour
                     	FROM [User]
                     	WHERE Username = ?
                     )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, courierUserName);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    return rs.getInt("Status");
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return -1;
    }

    @Override
    public int insertTransportOffer(String couriersUserName, int packageId, BigDecimal pricePercentage) {
        if (getCourierStatus(couriersUserName) != 0) {
            return -1;
        }

        if (pricePercentage == null) {
            double pricePct = PRICE_PERCENTAGE_LOWER
                    + Math.random() * (PRICE_PERCENTAGE_UPPER - PRICE_PERCENTAGE_LOWER);
            pricePercentage = BigDecimal.valueOf(pricePct);
        }

        String sql = """
                     INSERT
                     INTO TransportOffer
                     (IdPack, IdCour, DeliveryPricePercentage)
                     VALUES
                     (?, (
                        SELECT IdUser
                        FROM [User]
                        WHERE Username = ?
                     ), ?)""";
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);) {
            ps.setInt(1, packageId);
            ps.setString(2, couriersUserName);
            ps.setBigDecimal(3, pricePercentage);
            if (ps.executeUpdate() == 1) {
                try (ResultSet rs = ps.getGeneratedKeys();) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                } catch (SQLException ex) {
                    Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return -1;
    }

    // 0 - letter, 1 - standard, 2 - fragile
    private static final double[] INITIAL_PRICES = {10, 25, 75};
    private static final double[] WEIGHT_FACTORS = {0, 1, 2};
    private static final double[] PRICES_PER_KG = {0, 100, 300};

    private double euclideanDistance(int x1, int y1, int x2, int y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }

    private BigDecimal calculateDeliveryPrice(int i, BigDecimal weight, double euclideanDistance, BigDecimal pct) {
        return BigDecimal.valueOf(INITIAL_PRICES[i])
                .add(BigDecimal.valueOf(WEIGHT_FACTORS[i])
                        .multiply(weight)
                        .multiply(BigDecimal.valueOf(PRICES_PER_KG[i])))
                .multiply(BigDecimal.valueOf(euclideanDistance))
                .multiply(BigDecimal.ONE
                        .add(pct
                                .divide(BigDecimal.valueOf(100))));
    }

    @Override
    public boolean acceptAnOffer(int offerId) {
        String sql = """
                     SELECT IdPack, IdCour, DeliveryPricePercentage
                     FROM TransportOffer
                     WHERE IdTranOff = ?""";
        int packageId, courierId;
        BigDecimal deliveryPricePercentage;
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, offerId);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    packageId = rs.getInt("IdPack");
                    courierId = rs.getInt("IdCour");
                    deliveryPricePercentage = rs.getBigDecimal("DeliveryPricePercentage");
                } else {
                    return false;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }

        sql = """
              SELECT IdDisFrom, IdDisTo, PackageType, PackageWeight
              FROM Package
              WHERE IdPack = ?""";
        int fromDistrictId, toDistrictId, type;
        BigDecimal weight;
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    fromDistrictId = rs.getInt("IdDisFrom");
                    toDistrictId = rs.getInt("IdDisTo");
                    type = rs.getInt("PackageType");
                    weight = rs.getBigDecimal("PackageWeight");
                } else {
                    return false;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }

        sql = """
              SELECT XCoordinate, YCoordinate
              FROM District
              WHERE IdDis = ?""";
        int xFrom, yFrom;
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, fromDistrictId);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    xFrom = rs.getInt("XCoordinate");
                    yFrom = rs.getInt("YCoordinate");
                } else {
                    return false;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }

        int xTo, yTo;
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, toDistrictId);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    xTo = rs.getInt("XCoordinate");
                    yTo = rs.getInt("YCoordinate");
                } else {
                    return false;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        
        double euclideanDistance = euclideanDistance(xFrom, yFrom, xTo, yTo);
        BigDecimal deliveryPrice = calculateDeliveryPrice(type, weight, euclideanDistance, deliveryPricePercentage);
        Timestamp acceptanceTime = new Timestamp(System.currentTimeMillis());

        sql = """
              UPDATE Package
              SET DeliveryStatus = 1, DeliveryPrice = ?,
              AcceptanceTime = ?, IdCour = ?
              WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setBigDecimal(1, deliveryPrice);
            ps.setTimestamp(2, acceptanceTime);
            ps.setInt(3, courierId);
            ps.setInt(4, packageId);
            if (ps.executeUpdate() != 1) {
                return false;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }

        sql = """
              DELETE
              FROM TransportOffer
              WHERE IdTranOff = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, offerId);
            if (ps.executeUpdate() != 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public List<Integer> getAllOffers() {
        List<Integer> allOffers = new ArrayList<>();
        String sql = """
                     SELECT IdTranOff
                     FROM TransportOffer""";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                allOffers.add(rs.getInt("IdTranOff"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allOffers;
    }

    @Override
    public List<Pair<Integer, BigDecimal>> getAllOffersForPackage(int packageId) {
        List<Pair<Integer, BigDecimal>> allOffersForPackage = new ArrayList<>();
        String sql = """
                     SELECT IdTranOff, DeliveryPricePercentage
                     FROM TransportOffer
                     WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery();) {
                while (rs.next()) {
                    allOffersForPackage.add(new ns190109_Pair<>(
                            rs.getInt("IdTranOff"), rs.getBigDecimal("DeliveryPricePercentage"))
                    );
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allOffersForPackage;
    }

    @Override
    public boolean deletePackage(int packageId) {
        String sql = """
                     DELETE
                     FROM Package
                     WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, packageId);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public boolean changeWeight(int packageId, BigDecimal newWeight) {
        String sql = """
                     UPDATE Package
                     SET PackageWeight = ?
                     WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setBigDecimal(1, newWeight);
            ps.setInt(2, packageId);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public boolean changeType(int packageId, int newType) {
        String sql = """
                     UPDATE Package
                     SET PackageType = ?
                     WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, newType);
            ps.setInt(2, packageId);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public Integer getDeliveryStatus(int packageId) {
        String sql = """
                     SELECT DeliveryStatus
                     FROM Package
                     WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    return rs.getInt("DeliveryStatus");
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    @Override
    public BigDecimal getPriceOfDelivery(int packageId) {
        String sql = """
                     SELECT DeliveryPrice
                     FROM Package
                     WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    return rs.getBigDecimal("DeliveryPrice");
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    @Override
    public Date getAcceptanceTime(int packageId) {
        String sql = """
                     SELECT AcceptanceTime
                     FROM Package
                     WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    Timestamp acceptanceTime = rs.getTimestamp("AcceptanceTime");
                    return new Date(acceptanceTime.getTime());
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    @Override
    public List<Integer> getAllPackagesWithSpecificType(int type) {
        List<Integer> allPackagesWithSpecificType = new ArrayList<>();
        String sql = """
                     SELECT IdPack
                     FROM Package
                     WHERE PackageType = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, type);
            try (ResultSet rs = ps.executeQuery();) {
                while (rs.next()) {
                    allPackagesWithSpecificType.add(rs.getInt("IdPack"));
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allPackagesWithSpecificType;
    }

    @Override
    public List<Integer> getAllPackages() {
        List<Integer> allPackages = new ArrayList<>();
        String sql = """
                     SELECT IdPack
                     FROM Package""";
        try (PreparedStatement ps = connection.prepareStatement(sql); ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                allPackages.add(rs.getInt("IdPack"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return allPackages;
    }

    @Override
    public List<Integer> getDrive(String courierUsername) {
        if (getCourierStatus(courierUsername) != 1) {
            return null;
        }
        List<Integer> drive = new ArrayList<>();
        String sql = """
                     SELECT IdPack
                     FROM Package
                     WHERE IdCour = (
                     	SELECT IdUser
                     	FROM [User]
                     	WHERE Username = ?
                     )
                     AND (
                     	DeliveryStatus = 1
                     	OR DeliveryStatus = 2
                     )
                     AND AcceptanceTime < (
                     	SELECT StartTime
                     	FROM Drive
                     	WHERE IdCour = (
                     		SELECT IdUser
                     		FROM [User]
                     		WHERE Username = ?
                     	)
                     )
                     ORDER BY AcceptanceTime ASC""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, courierUsername);
            ps.setString(2, courierUsername);
            try (ResultSet rs = ps.executeQuery();) {
                while (rs.next()) {
                    drive.add(rs.getInt("IdPack"));
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return drive;
    }

    private boolean startDrive(String courierUserName) {
        String sql = """
                     INSERT
                     INTO Drive
                     (IdCour, StartTime)
                     VALUES
                     ((
                     	SELECT IdUser
                     	FROM [User]
                     	WHERE Username = ?
                     ), ?)""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, courierUserName);
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            if (ps.executeUpdate() != 1) {
                return false;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }

        sql = """
              UPDATE Courier
              SET Status = 1
              WHERE IdCour = (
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
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    private int[] getFromCoordinates(int packageId) {
        String sql = """
                     SELECT XCoordinate, YCoordinate
                     FROM Package P JOIN District D
                     ON P.IdDisFrom = D.IdDis
                     WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    return new int[]{rs.getInt("XCoordinate"), rs.getInt("YCoordinate")};
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private int[] getToCoordinates(int packageId) {
        String sql = """
                     SELECT XCoordinate, YCoordinate
                     FROM Package P JOIN District D
                     ON P.IdDisTo = D.IdDis
                     WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    return new int[]{rs.getInt("XCoordinate"), rs.getInt("YCoordinate")};
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private int[] getDriveCoordinates(String courierUserName) {
        String sql = """
                     SELECT XCoord, YCoord
                     FROM Drive
                     WHERE IdCour = (
                     	SELECT IdUser
                     	FROM [User]
                     	WHERE Username = ?
                     )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, courierUserName);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    return new int[]{rs.getInt("XCoord"), rs.getInt("YCoord")};
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private boolean changeDriveCoordinates(String courierUserName, int newXCoord, int newYCoord) {
        String sql = """
                     UPDATE Drive
                     SET XCoord = ?, YCoord = ?
                     WHERE IdCour = (
                     	SELECT IdUser
                     	FROM [User]
                     	WHERE Username = ?
                     )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, newXCoord);
            ps.setInt(2, newYCoord);
            ps.setString(3, courierUserName);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    private boolean changeDriveDeliveryInformation(String courierUserName, int packageId) {
        BigDecimal deliveryPrice = getPriceOfDelivery(packageId);
        if (deliveryPrice == null) {
            return false;
        }

        String sql = """
                     UPDATE Drive
                     SET TotalDeliveredPackagesNum = TotalDeliveredPackagesNum + 1,
                     TotalDeliveryPrice = TotalDeliveryPrice + ?
                     WHERE IdCour = (
                     	SELECT IdUser
                     	FROM [User]
                     	WHERE Username = ?
                     )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setBigDecimal(1, deliveryPrice);
            ps.setString(2, courierUserName);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    private boolean changeDriveFuelInformation(String courierUserName, double euclideanDistance) {
        String sql = """
                     SELECT FuelConsumption
                     FROM Courier C JOIN Vehicle V
                     ON C.IdVeh = V.IdVeh
                     WHERE IdCour = (
                        SELECT IdUser
                        FROM [User]
                        WHERE Username = ?
                     )""";
        BigDecimal fuelConsumption;
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, courierUserName);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    fuelConsumption = rs.getBigDecimal("FuelConsumption");
                } else {
                    return false;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }

        BigDecimal consumption = fuelConsumption.multiply(BigDecimal.valueOf(euclideanDistance));

        sql = """
              UPDATE Drive
              SET TotalFuelConsumption = TotalFuelConsumption + ?
              WHERE IdCour = (
                SELECT IdUser
                FROM [User]
                WHERE Username = ?
              )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setBigDecimal(1, consumption);
            ps.setString(2, courierUserName);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    private boolean changeDeliveryStatus(int packageId, int newDeliveryStatus) {
        String sql = """
                     UPDATE Package
                     SET DeliveryStatus = ?
                     WHERE IdPack = ?""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, newDeliveryStatus);
            ps.setInt(2, packageId);
            if (ps.executeUpdate() == 1) {
                return true;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    // 0 - gas, 1 - diesel, 2 - gasoline
    private static final double[] FUEL_PRICES = {15, 32, 36};

    private BigDecimal calculateFuelPrice(String courierUserName, BigDecimal consumption) {
        String sql = """
                     SELECT FuelType
                     FROM Courier C JOIN Vehicle V
                     ON C.IdVeh = V.IdVeh
                     WHERE IdCour = (
                        SELECT IdUser
                        FROM [User]
                        WHERE Username = ?
                     )""";
        int i;
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, courierUserName);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    i = rs.getInt("FuelType");
                } else {
                    return BigDecimal.valueOf(-1);
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
                return BigDecimal.valueOf(-1);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return BigDecimal.valueOf(-1);
        }
        return consumption.multiply(BigDecimal.valueOf(FUEL_PRICES[i]));
    }

    private boolean endDrive(String courierUserName) {
        String sql = """
                     SELECT TotalDeliveredPackagesNum,
                     TotalDeliveryPrice, TotalFuelConsumption
                     FROM Drive
                     WHERE IdCour = (
                        SELECT IdUser
                        FROM [User]
                        WHERE Username = ?
                     )""";
        int totalDeliveredPackagesNum;
        BigDecimal totalDeliveryPrice, totalFuelConsumption;
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setString(1, courierUserName);
            try (ResultSet rs = ps.executeQuery();) {
                if (rs.next()) {
                    totalDeliveredPackagesNum = rs.getInt("TotalDeliveredPackagesNum");
                    totalDeliveryPrice = rs.getBigDecimal("TotalDeliveryPrice");
                    totalFuelConsumption = rs.getBigDecimal("TotalFuelConsumption");
                } else {
                    return false;
                }
            } catch (SQLException ex) {
                Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }

        BigDecimal totalFuelPrice = calculateFuelPrice(courierUserName, totalFuelConsumption);
        BigDecimal profit = totalDeliveryPrice.subtract(totalFuelPrice);

        sql = """
                     UPDATE Courier
                     SET Status = 0,
                     DeliveredPackagesNum = DeliveredPackagesNum + ?,
                     Profit = Profit + ?
                     WHERE IdCour = (
                        SELECT IdUser
                        FROM [User]
                        WHERE Username = ?
                     )""";
        try (PreparedStatement ps = connection.prepareStatement(sql);) {
            ps.setInt(1, totalDeliveredPackagesNum);
            ps.setBigDecimal(2, profit);
            ps.setString(3, courierUserName);
            if (ps.executeUpdate() != 1) {
                return false;
            }
        } catch (SQLException ex) {
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }

        sql = """
              DELETE
              FROM Drive
              WHERE IdCour = (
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
            Logger.getLogger(ns190109_PackageOperations.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public int driveNextPackage(String courierUserName) {
        int courierStatus = getCourierStatus(courierUserName);
        if (courierStatus != 0 && courierStatus != 1) {
            return 2;
        }

        if (courierStatus == 0) {
            // start drive
            if (!startDrive(courierUserName)) {
                return 2;
            }
        }

        List<Integer> packagesForDelivery = getDrive(courierUserName);
        if (packagesForDelivery == null) {
            return 2;
        }

        if (courierStatus == 0) {
            // pick up first package
            int firstPackageId = packagesForDelivery.get(0);
            int[] fromCoords = getFromCoordinates(firstPackageId);
            if (fromCoords == null) {
                return 2;
            }
            // changeDriveFuelInformation ?
            if (!changeDriveCoordinates(courierUserName, fromCoords[0], fromCoords[1])) {
                return 2;
            }
            if (!changeDeliveryStatus(firstPackageId, 2)) {
                return 2;
            }
        }

        if (!packagesForDelivery.isEmpty()) {
            // drive next package
            int nextPackageId = packagesForDelivery.get(0);
            int nextPackageDeliveryStatus = getDeliveryStatus(nextPackageId);
            if (nextPackageDeliveryStatus != 1 && nextPackageDeliveryStatus != 2) {
                return 2;
            }

            int[] driveCoords = getDriveCoordinates(courierUserName);
            if (driveCoords == null) {
                return 2;
            }

            if (nextPackageDeliveryStatus == 2) {
                // deliver next package
                int[] toCoords = getToCoordinates(nextPackageId);
                if (toCoords == null) {
                    return 2;
                }
                double euclideanDistance
                        = euclideanDistance(toCoords[0], toCoords[1], driveCoords[0], driveCoords[1]);
                if (!changeDriveFuelInformation(courierUserName, euclideanDistance)) {
                    return 2;
                }
                if (!changeDriveDeliveryInformation(courierUserName, nextPackageId)) {
                    return 2;
                }
                if (!changeDriveCoordinates(courierUserName, toCoords[0], toCoords[1])) {
                    return 2;
                }
                if (!changeDeliveryStatus(nextPackageId, 3)) {
                    return 2;
                }
                driveNextPackage(courierUserName);
                return nextPackageId;
            }

            if (nextPackageDeliveryStatus == 1) {
                // pick up next package
                int[] fromCoords = getFromCoordinates(nextPackageId);
                if (fromCoords == null) {
                    return 2;
                }
                double euclideanDistance
                        = euclideanDistance(fromCoords[0], fromCoords[1], driveCoords[0], driveCoords[1]);
                if (!changeDriveFuelInformation(courierUserName, euclideanDistance)) {
                    return 2;
                }
                if (!changeDriveCoordinates(courierUserName, fromCoords[0], fromCoords[1])) {
                    return 2;
                }
                if (!changeDeliveryStatus(nextPackageId, 2)) {
                    return 2;
                }
                return nextPackageId;
            }
        } else {
            // end drive
            if (endDrive(courierUserName)) {
                return -1;
            } else {
                return 2;
            }
        }
        return 2;
    }

}
