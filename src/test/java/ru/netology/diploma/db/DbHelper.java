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

    // ===== Очистка БД перед тестом =====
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

    // ===== Количество записей в таблицах =====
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

    // ===== Последний статус платежа (с ожиданием) =====
    public static String getLastPaymentStatus() {
        String sql = "SELECT status FROM payment_entity ORDER BY created DESC LIMIT 1";
        for (int i = 0; i < 30; i++) {
            String status = getString(sql);
            if (status != null) {
                return status;
            }
            sleep();
        }
        return null;
    }

    // ===== Последний статус кредита (с ожиданием) =====
    public static String getLastCreditStatus() {
        String sql = "SELECT status FROM credit_request_entity ORDER BY created DESC LIMIT 1";
        for (int i = 0; i < 30; i++) {
            String status = getString(sql);
            if (status != null) {
                return status;
            }
            sleep();
        }
        return null;
    }

    // ===== Количество записей в order_entity с ожиданием =====
    public static int getOrderCountWithWait() {
        for (int i = 0; i < 30; i++) {
            int count = getCount("order_entity");
            if (count > 0) {
                return count;
            }
            sleep();
        }
        return getCount("order_entity");
    }

    // ===== Количество записей в payment_entity с ожиданием =====
    public static int getPaymentCountWithWait() {
        for (int i = 0; i < 30; i++) {
            int count = getCount("payment_entity");
            if (count > 0) {
                return count;
            }
            sleep();
        }
        return getCount("payment_entity");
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

    private static void sleep() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ===== Проверка: нет ли данных карты в БД =====
    public static boolean isCardDataStored() {
        String sql = "SELECT COUNT(*) FROM payment_entity WHERE transaction_id LIKE '%4444%' OR transaction_id LIKE '%IVAN%'";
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