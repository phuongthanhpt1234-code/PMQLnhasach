package com.bookstore.dao;

import com.bookstore.config.MySQLConnect;
import com.bookstore.model.Customer;
import com.bookstore.util.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {
    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(rs.getString("customer_id"), rs.getString("name"), rs.getString("phone"), rs.getInt("points"));
    }

    public List<Customer> selectAll() {
        List<Customer> list = new ArrayList<>();
        try (Connection c = MySQLConnect.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM customers ORDER BY customer_id")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw AppException.of(e); }
        return list;
    }

    public Customer selectById(String id) {
        try (Connection c = MySQLConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM customers WHERE customer_id=?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw AppException.of(e); }
    }

    public int insert(Customer x) {
        return exec("INSERT INTO customers(customer_id, name, phone, points) VALUES (?,?,?,?)",
                x.getCustomerId(), x.getName(), emptyToNull(x.getPhone()), x.getPoints());
    }

    public int update(Customer x) {
        return exec("UPDATE customers SET name=?, phone=?, points=? WHERE customer_id=?",
                x.getName(), emptyToNull(x.getPhone()), x.getPoints(), x.getCustomerId());
    }

    public int delete(String id) { return exec("DELETE FROM customers WHERE customer_id=?", id); }

    /** Trừ điểm đã dùng và cộng điểm mới trong cùng giao dịch thanh toán. */
    public int adjustPoints(Connection c, String id, int used, int earned) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE customers SET points = points - ? + ? WHERE customer_id = ? AND points >= ?")) {
            ps.setInt(1, used); ps.setInt(2, earned); ps.setString(3, id); ps.setInt(4, used);
            return ps.executeUpdate();
        }
    }

    private static String emptyToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }

    private int exec(String sql, Object... args) {
        try (Connection c = MySQLConnect.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            return ps.executeUpdate();
        } catch (SQLException e) { throw AppException.of(e); }
    }
}
