package com.bookstore.dao;

import com.bookstore.config.MySQLConnect;
import com.bookstore.model.Category;
import com.bookstore.util.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public List<Category> selectAll() {
        List<Category> list = new ArrayList<>();
        try (Connection c = MySQLConnect.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM categories ORDER BY category_id")) {
            while (rs.next()) list.add(new Category(rs.getString("category_id"), rs.getString("category_name")));
        } catch (SQLException e) { throw AppException.of(e); }
        return list;
    }

    public int insert(Category x) {
        return exec("INSERT INTO categories(category_id, category_name) VALUES (?, ?)", x.getCategoryId(), x.getCategoryName());
    }

    public int update(Category x) {
        return exec("UPDATE categories SET category_name=? WHERE category_id=?", x.getCategoryName(), x.getCategoryId());
    }

    public int delete(String id) {
        return exec("DELETE FROM categories WHERE category_id=?", id);
    }

    private int exec(String sql, Object... args) {
        try (Connection c = MySQLConnect.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            return ps.executeUpdate();
        } catch (SQLException e) { throw AppException.of(e); }
    }
}
