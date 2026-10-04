package com.bookstore.dao;

import com.bookstore.config.MySQLConnect;
import com.bookstore.model.Invoice;
import com.bookstore.util.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {
    private static final String SELECT =
            "SELECT i.*, e.name AS emp_name, c.name AS cus_name FROM invoices i " +
            "JOIN employees e ON i.employee_id = e.employee_id " +
            "LEFT JOIN customers c ON i.customer_id = c.customer_id ";

    private Invoice map(ResultSet rs) throws SQLException {
        Invoice v = new Invoice();
        v.setInvoiceId(rs.getString("invoice_id"));
        v.setEmployeeId(rs.getString("employee_id"));
        v.setEmployeeName(rs.getString("emp_name"));
        v.setCustomerId(rs.getString("customer_id"));
        v.setCustomerName(rs.getString("cus_name"));
        v.setCreatedAt(rs.getTimestamp("created_at"));
        v.setDiscount(rs.getDouble("discount"));
        v.setTotal(rs.getDouble("total"));
        return v;
    }

    /** Lưu hóa đơn trong giao dịch do BUS điều khiển. */
    public void insert(Connection c, Invoice v) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO invoices(invoice_id, employee_id, customer_id, created_at, discount, total) VALUES (?,?,?,?,?,?)")) {
            ps.setString(1, v.getInvoiceId());
            ps.setString(2, v.getEmployeeId());
            ps.setString(3, v.getCustomerId());
            ps.setTimestamp(4, v.getCreatedAt());
            ps.setDouble(5, v.getDiscount());
            ps.setDouble(6, v.getTotal());
            ps.executeUpdate();
        }
    }

    public List<Invoice> selectByRange(Timestamp from, Timestamp to) {
        List<Invoice> list = new ArrayList<>();
        try (Connection c = MySQLConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE i.created_at >= ? AND i.created_at < ? ORDER BY i.created_at DESC")) {
            ps.setTimestamp(1, from); ps.setTimestamp(2, to);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw AppException.of(e); }
        return list;
    }

    /** {số hóa đơn, doanh thu} trong khoảng thời gian. */
    public double[] summary(Timestamp from, Timestamp to) {
        try (Connection c = MySQLConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*), COALESCE(SUM(total),0) FROM invoices WHERE created_at >= ? AND created_at < ?")) {
            ps.setTimestamp(1, from); ps.setTimestamp(2, to);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return new double[]{rs.getInt(1), rs.getDouble(2)}; }
        } catch (SQLException e) { throw AppException.of(e); }
    }

    /** Mỗi dòng: {ngày (String), số hóa đơn (Integer), doanh thu (Double)}. */
    public List<Object[]> revenueByDay(Timestamp from, Timestamp to) {
        List<Object[]> list = new ArrayList<>();
        try (Connection c = MySQLConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT DATE(created_at) d, COUNT(*) n, SUM(total) s FROM invoices " +
                     "WHERE created_at >= ? AND created_at < ? GROUP BY DATE(created_at) ORDER BY d")) {
            ps.setTimestamp(1, from); ps.setTimestamp(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new Object[]{rs.getString("d"), rs.getInt("n"), rs.getDouble("s")});
            }
        } catch (SQLException e) { throw AppException.of(e); }
        return list;
    }
}
