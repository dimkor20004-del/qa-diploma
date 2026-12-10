package ru.netology.diploma.db;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DbHelper {

    private static final BasicDataSource DS = new BasicDataSource();

    static {
        DS.setUrl(System.getProperty("db.url", "jdbc:mysql://localhost:3306/app"));
        DS.setUsername(System.getProperty("db.user", "app"));
        DS.setPassword(System.getProperty("db.password", "pass"));
        DS.setMaxTotal(5);
    }

    private static Connection getConnection() throws SQLException {
        return DS.getConnection();
    }

    public static void cleanDatabase() {
        try (Connection conn = getConnection();
             PreparedStatement ps1 = conn.prepareStatement("DELETE FROM order_entity");
             PreparedStatement ps2 = conn.prepareStatement("DELETE FROM payment_entity");
             PreparedStatement ps3 = conn.prepareStatement("DELETE FROM credit_request_entity")) {
            ps1.executeUpdate();
            ps2.executeUpdate();
            ps3.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось очистить БД", e);
        }
    }

    public static int getPaymentCount() {
        return getCount("payment_entity");
    }

    public static int getCreditCount() {
        return getCount("credit_request_entity");
    }

    public static int getOrderCount() {
        return getCount("order_entity");
    }

    private static int getCount(String table) {
        String sql = "SELECT COUNT(*) FROM " + table;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось получить count из " + table, e);
        }
    }

    public static String getLastPaymentStatus() {
        String sql = "SELECT status FROM payment_entity ORDER BY created DESC LIMIT 1";
        return getString(sql);
    }

    public static String getLastCreditStatus() {
        String sql = "SELECT status FROM credit_request_entity ORDER BY created DESC LIMIT 1";
        return getString(sql);
    }

    private static String getString(String sql) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString(1);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось выполнить запрос: " + sql, e);
        }
    }

    public static boolean isCardDataStored() {
        String sql = "SELECT COUNT(*) FROM payment_entity WHERE transaction_id LIKE '%4444%'";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось проверить данные карты", e);
        }
    }
}
