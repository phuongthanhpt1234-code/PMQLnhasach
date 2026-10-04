package com.bookstore.dao;

import com.bookstore.config.MySQLConnect;
import com.bookstore.model.Book;
import com.bookstore.util.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    private static final String SELECT =
            "SELECT b.*, c.category_name FROM books b LEFT JOIN categories c ON b.category_id = c.category_id";

    private Book map(ResultSet rs) throws SQLException {
        Book b = new Book(rs.getString("book_id"), rs.getString("title"), rs.getString("author"),
                rs.getString("category_id"), rs.getDouble("price"), rs.getInt("quantity"), rs.getString("publisher"));
        b.setCategoryName(rs.getString("category_name"));
        return b;
    }

    /** Lấy danh sách tất cả sách trong CSDL. */
    public List<Book> selectAll() {
        List<Book> list = new ArrayList<>();
        try (Connection c = MySQLConnect.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SELECT + " ORDER BY b.book_id")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw AppException.of(e); }
        return list;
    }

    public Book selectById(String id) {
        try (Connection c = MySQLConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + " WHERE b.book_id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw AppException.of(e); }
    }

    public int insert(Book b) {
        return exec("INSERT INTO books(book_id, title, author, category_id, price, quantity, publisher) VALUES (?,?,?,?,?,?,?)",
                b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategoryId(), b.getPrice(), b.getQuantity(), b.getPublisher());
    }

    /** Cập nhật thông tin sách / số lượng tồn kho. */
    public int update(Book b) {
        return exec("UPDATE books SET title=?, author=?, category_id=?, price=?, quantity=?, publisher=? WHERE book_id=?",
                b.getTitle(), b.getAuthor(), b.getCategoryId(), b.getPrice(), b.getQuantity(), b.getPublisher(), b.getBookId());
    }

    public int delete(String bookId) {
        return exec("DELETE FROM books WHERE book_id=?", bookId);
    }

    /** Trừ tồn kho trong một giao dịch; trả về 0 nếu không đủ số lượng. */
    public int decreaseStock(Connection c, String bookId, int qty) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE books SET quantity = quantity - ? WHERE book_id = ? AND quantity >= ?")) {
            ps.setInt(1, qty); ps.setString(2, bookId); ps.setInt(3, qty);
            return ps.executeUpdate();
        }
    }

    private int exec(String sql, Object... args) {
        try (Connection c = MySQLConnect.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            return ps.executeUpdate();
        } catch (SQLException e) { throw AppException.of(e); }
    }
}
