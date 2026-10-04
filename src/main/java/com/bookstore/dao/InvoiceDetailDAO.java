package com.bookstore.dao;

import com.bookstore.config.MySQLConnect;
import com.bookstore.model.InvoiceDetail;
import com.bookstore.util.AppException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDetailDAO {
    public void insert(Connection c, InvoiceDetail d) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO invoice_details(invoice_id, book_id, quantity, unit_price) VALUES (?,?,?,?)")) {
            ps.setString(1, d.getInvoiceId());
            ps.setString(2, d.getBookId());
            ps.setInt(3, d.getQuantity());
            ps.setDouble(4, d.getUnitPrice());
            ps.executeUpdate();
        }
    }

    public List<InvoiceDetail> selectByInvoice(String invoiceId) {
        List<InvoiceDetail> list = new ArrayList<>();
        try (Connection c = MySQLConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT d.*, b.title FROM invoice_details d JOIN books b ON d.book_id = b.book_id " +
                     "WHERE d.invoice_id = ? ORDER BY d.id")) {
            ps.setString(1, invoiceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    InvoiceDetail d = new InvoiceDetail(rs.getString("book_id"), rs.getString("title"),
                            rs.getInt("quantity"), rs.getDouble("unit_price"));
                    d.setInvoiceId(invoiceId);
                    list.add(d);
                }
            }
        } catch (SQLException e) { throw AppException.of(e); }
        return list;
    }

    /** Mỗi dòng: {mã sách, tên sách, số lượng bán (Integer), doanh thu (Double)}. */
    public List<Object[]> topBooks(Timestamp from, Timestamp to, int limit) {
        List<Object[]> list = new ArrayList<>();
        try (Connection c = MySQLConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT b.book_id, b.title, SUM(d.quantity) q, SUM(d.quantity * d.unit_price) s " +
                     "FROM invoice_details d JOIN invoices i ON d.invoice_id = i.invoice_id " +
                     "JOIN books b ON d.book_id = b.book_id " +
                     "WHERE i.created_at >= ? AND i.created_at < ? " +
                     "GROUP BY b.book_id, b.title ORDER BY q DESC LIMIT ?")) {
            ps.setTimestamp(1, from); ps.setTimestamp(2, to); ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new Object[]{rs.getString("book_id"), rs.getString("title"),
                        rs.getInt("q"), rs.getDouble("s")});
            }
        } catch (SQLException e) { throw AppException.of(e); }
        return list;
    }
}
