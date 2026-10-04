package com.bookstore.dao;

import com.bookstore.config.MySQLConnect;
import com.bookstore.model.Employee;
import com.bookstore.util.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    private Employee map(ResultSet rs) throws SQLException {
        return new Employee(rs.getString("employee_id"), rs.getString("name"), rs.getString("role"),
                rs.getString("username"), rs.getString("password"), rs.getInt("status") == 1);
    }

    public List<Employee> selectAll() {
        List<Employee> list = new ArrayList<>();
        try (Connection c = MySQLConnect.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM employees ORDER BY employee_id")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw AppException.of(e); }
        return list;
    }

    public Employee selectById(String id) { return selectOne("employee_id", id); }
    public Employee selectByUsername(String username) { return selectOne("username", username); }

    private Employee selectOne(String col, String val) {
        try (Connection c = MySQLConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM employees WHERE " + col + " = ?")) {
            ps.setString(1, val);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw AppException.of(e); }
    }

    public int insert(Employee e) {
        return exec("INSERT INTO employees(employee_id, name, role, username, password, status) VALUES (?,?,?,?,?,?)",
                e.getEmployeeId(), e.getName(), e.getRole(), e.getUsername(), e.getPassword(), e.isActive() ? 1 : 0);
    }

    /** Cập nhật; chỉ ghi đè mật khẩu khi changePassword = true (e.password là mã băm). */
    public int update(Employee e, boolean changePassword) {
        if (changePassword) {
            return exec("UPDATE employees SET name=?, role=?, username=?, password=?, status=? WHERE employee_id=?",
                    e.getName(), e.getRole(), e.getUsername(), e.getPassword(), e.isActive() ? 1 : 0, e.getEmployeeId());
        }
        return exec("UPDATE employees SET name=?, role=?, username=?, status=? WHERE employee_id=?",
                e.getName(), e.getRole(), e.getUsername(), e.isActive() ? 1 : 0, e.getEmployeeId());
    }

    public int delete(String id) { return exec("DELETE FROM employees WHERE employee_id=?", id); }

    private int exec(String sql, Object... args) {
        try (Connection c = MySQLConnect.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            return ps.executeUpdate();
        } catch (SQLException e) { throw AppException.of(e); }
    }
}
