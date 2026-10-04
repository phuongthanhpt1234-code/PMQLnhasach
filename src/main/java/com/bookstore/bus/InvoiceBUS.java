package com.bookstore.bus;

import com.bookstore.config.MySQLConnect;
import com.bookstore.dao.*;
import com.bookstore.model.*;
import com.bookstore.util.AppException;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Nghiệp vụ bán hàng: kiểm tra tồn kho, tính tiền, giảm giá theo điểm, lập hóa đơn (giao dịch). */
public class InvoiceBUS {
    public static final double POINT_VALUE = 1000;   // 1 điểm = giảm 1.000đ
    public static final double EARN_RATE = 10000;    // mỗi 10.000đ thanh toán = 1 điểm
    public static final double MAX_DISCOUNT_RATE = 0.5; // tối đa giảm 50% hóa đơn

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final InvoiceDetailDAO detailDAO = new InvoiceDetailDAO();
    private final BookDAO bookDAO = new BookDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    public double subtotal(List<InvoiceDetail> details) {
        return details.stream().mapToDouble(InvoiceDetail::getAmount).sum();
    }

    public double discount(double subtotal, Customer customer, boolean usePoints) {
        if (!usePoints || customer == null || customer.getPoints() <= 0) return 0;
        double byPoints = customer.getPoints() * POINT_VALUE;
        double cap = Math.floor(subtotal * MAX_DISCOUNT_RATE / POINT_VALUE) * POINT_VALUE;
        return Math.min(byPoints, cap);
    }

    /** Kiểm tra tồn kho hiện tại (đọc mới từ CSDL) có đủ bán không. */
    public void checkStock(String bookId, int qty) {
        Book b = bookDAO.selectById(bookId);
        if (b == null) throw new AppException("Sách không còn tồn tại trong hệ thống.");
        if (qty > b.getQuantity())
            throw new AppException("Sách '" + b.getTitle() + "' chỉ còn " + b.getQuantity() + " cuốn trong kho.");
    }

    public Invoice checkout(Employee employee, Customer customer, List<InvoiceDetail> details, boolean usePoints) {
        if (details == null || details.isEmpty()) throw new AppException("Giỏ hàng đang trống.");
        for (InvoiceDetail d : details) checkStock(d.getBookId(), d.getQuantity());

        double sub = subtotal(details);
        double disc = discount(sub, customer, usePoints);
        int usedPoints = (int) Math.ceil(disc / POINT_VALUE);
        int earned = (int) ((sub - disc) / EARN_RATE);

        Invoice inv = new Invoice();
        inv.setInvoiceId("HD" + new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new java.util.Date()));
        inv.setEmployeeId(employee.getEmployeeId());
        inv.setEmployeeName(employee.getName());
        if (customer != null) { inv.setCustomerId(customer.getCustomerId()); inv.setCustomerName(customer.getName()); }
        inv.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        inv.setDiscount(disc);
        inv.setTotal(sub - disc);
        inv.setDetails(details);

        Connection c = null;
        try {
            c = MySQLConnect.getConnection();
            c.setAutoCommit(false);
            invoiceDAO.insert(c, inv);
            for (InvoiceDetail d : details) {
                d.setInvoiceId(inv.getInvoiceId());
                detailDAO.insert(c, d);
                if (bookDAO.decreaseStock(c, d.getBookId(), d.getQuantity()) == 0)
                    throw new AppException("Sách '" + d.getBookTitle() + "' không đủ số lượng tồn kho.");
            }
            if (customer != null && customerDAO.adjustPoints(c, customer.getCustomerId(), usedPoints, earned) == 0)
                throw new AppException("Điểm tích lũy của khách hàng không đủ.");
            c.commit();
        } catch (SQLException e) {
            rollback(c);
            throw AppException.of(e);
        } catch (RuntimeException e) {
            rollback(c);
            throw e;
        } finally {
            if (c != null) try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) { }
        }
        BookBUS.getInstance().load();
        return inv;
    }

    private void rollback(Connection c) {
        if (c != null) try { c.rollback(); } catch (SQLException ignored) { }
    }

    // ---------------- Thống kê / lịch sử ----------------
    private static Timestamp start(LocalDate d) { return Timestamp.valueOf(d.atStartOfDay()); }
    private static Timestamp endExclusive(LocalDate d) { return Timestamp.valueOf(d.plusDays(1).atStartOfDay()); }

    public List<Invoice> invoices(LocalDate from, LocalDate to) { return invoiceDAO.selectByRange(start(from), endExclusive(to)); }
    public double[] summary(LocalDate from, LocalDate to) { return invoiceDAO.summary(start(from), endExclusive(to)); }
    public List<Object[]> revenueByDay(LocalDate from, LocalDate to) { return invoiceDAO.revenueByDay(start(from), endExclusive(to)); }
    public List<Object[]> topBooks(LocalDate from, LocalDate to, int limit) { return detailDAO.topBooks(start(from), endExclusive(to), limit); }
    public List<InvoiceDetail> detailsOf(String invoiceId) { return detailDAO.selectByInvoice(invoiceId); }

    /** Dựng nội dung hóa đơn dạng văn bản để hiển thị / lưu file. */
    public String buildReceipt(Invoice inv) {
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
        if (inv.getDetails().isEmpty()) inv.setDetails(detailsOf(inv.getInvoiceId()));
        StringBuilder sb = new StringBuilder();
        sb.append("================ NHÀ SÁCH ================\n");
        sb.append("HÓA ĐƠN BÁN HÀNG\n");
        sb.append("Số HĐ    : ").append(inv.getInvoiceId()).append('\n');
        sb.append("Ngày     : ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(inv.getCreatedAt())).append('\n');
        sb.append("Thu ngân : ").append(inv.getEmployeeName()).append('\n');
        sb.append("Khách    : ").append(inv.getCustomerName() == null ? "Khách vãng lai" : inv.getCustomerName()).append('\n');
        sb.append("------------------------------------------\n");
        int i = 1;
        for (InvoiceDetail d : inv.getDetails()) {
            sb.append(i++).append(". ").append(d.getBookTitle()).append('\n');
            sb.append(String.format("     %d x %s = %s đ%n", d.getQuantity(), nf.format(d.getUnitPrice()), nf.format(d.getAmount())));
        }
        sb.append("------------------------------------------\n");
        sb.append(String.format("Tạm tính : %s đ%n", nf.format(inv.getSubtotal())));
        sb.append(String.format("Giảm giá : %s đ%n", nf.format(inv.getDiscount())));
        sb.append(String.format("THÀNH TIỀN: %s đ%n", nf.format(inv.getTotal())));
        sb.append("------------------------------------------\n");
        sb.append("Cảm ơn quý khách, hẹn gặp lại!\n");
        return sb.toString();
    }
}
