package com.bookstore.gui;

import com.bookstore.bus.BookBUS;
import com.bookstore.bus.InvoiceBUS;
import com.bookstore.model.Book;
import com.bookstore.model.Invoice;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ThongKeGUI extends JPanel implements Refreshable {
    private final InvoiceBUS bus = new InvoiceBUS();
    private final JTextField txtFrom = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 9);
    private final JTextField txtTo = new JTextField(LocalDate.now().toString(), 9);
    private final JLabel lblCount = new JLabel("0"), lblRevenue = new JLabel("0 đ"), lblAvg = new JLabel("0 đ");

    private final DefaultTableModel dayModel = ro("Ngày", "Số hóa đơn", "Doanh thu");
    private final DefaultTableModel topModel = ro("Mã", "Tên sách", "Đã bán", "Doanh thu");
    private final DefaultTableModel invModel = ro("Số HĐ", "Thời gian", "Thu ngân", "Khách hàng", "Giảm giá", "Thành tiền");
    private final DefaultTableModel lowModel = ro("Mã", "Tên sách", "Tồn kho");
    private final JTable invTable = new JTable(invModel);

    public ThongKeGUI() {
        super(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btn = UIUtil.button("Thống kê", UIUtil.PRIMARY);
        top.add(new JLabel("Từ ngày (yyyy-MM-dd):")); top.add(txtFrom);
        top.add(new JLabel("Đến ngày:")); top.add(txtTo); top.add(btn);
        btn.addActionListener(e -> reload());
        add(top, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.add(card("Số hóa đơn", lblCount));
        cards.add(card("Tổng doanh thu", lblRevenue));
        cards.add(card("Giá trị TB / hóa đơn", lblAvg));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Doanh thu theo ngày", scroll(dayModel, 2));
        tabs.addTab("Sách bán chạy", scroll(topModel, 2, 3));
        tabs.addTab("Lịch sử hóa đơn (nhấp đúp để xem)", new JScrollPane(styled(invTable, 4, 5)));
        tabs.addTab("Sách sắp hết (tồn ≤ 10)", scroll(lowModel, 2));

        invTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int r = invTable.getSelectedRow();
                if (e.getClickCount() == 2 && r >= 0) UIUtil.run(ThongKeGUI.this, () -> showInvoice(
                        String.valueOf(invModel.getValueAt(invTable.convertRowIndexToModel(r), 0))));
            }
        });

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(cards, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        reload();
    }

    private static DefaultTableModel ro(String... cols) {
        return new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
    }

    private static JTable styled(JTable t, int... rightCols) {
        UIUtil.styleTable(t);
        UIUtil.alignRight(t, rightCols);
        return t;
    }

    private static JScrollPane scroll(DefaultTableModel m, int... rightCols) { return new JScrollPane(styled(new JTable(m), rightCols)); }

    private static JPanel card(String title, JLabel value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0xD0D7DE)), new EmptyBorder(10, 14, 10, 14)));
        value.setFont(value.getFont().deriveFont(Font.BOLD, 22f));
        value.setForeground(UIUtil.PRIMARY);
        p.add(new JLabel(title), BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private void showInvoice(String invoiceId) {
        List<Invoice> all = bus.invoices(parse(txtFrom.getText()), parse(txtTo.getText()));
        for (Invoice inv : all) if (inv.getInvoiceId().equals(invoiceId)) { UIUtil.showReceipt(this, bus.buildReceipt(inv)); return; }
    }

    private static LocalDate parse(String s) {
        try { return LocalDate.parse(s.trim()); }
        catch (DateTimeParseException e) { throw new com.bookstore.util.AppException("Ngày không hợp lệ, định dạng đúng: yyyy-MM-dd (vd 2026-10-04)."); }
    }

    @Override public void reload() {
        UIUtil.run(this, () -> {
            LocalDate from = parse(txtFrom.getText()), to = parse(txtTo.getText());
            if (to.isBefore(from)) throw new com.bookstore.util.AppException("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu.");

            double[] s = bus.summary(from, to);
            lblCount.setText(String.valueOf((int) s[0]));
            lblRevenue.setText(UIUtil.money(s[1]));
            lblAvg.setText(UIUtil.money(s[0] == 0 ? 0 : s[1] / s[0]));

            dayModel.setRowCount(0);
            for (Object[] r : bus.revenueByDay(from, to)) dayModel.addRow(new Object[]{r[0], r[1], UIUtil.money((double) r[2])});
            topModel.setRowCount(0);
            for (Object[] r : bus.topBooks(from, to, 20)) topModel.addRow(new Object[]{r[0], r[1], r[2], UIUtil.money((double) r[3])});
            invModel.setRowCount(0);
            SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            for (Invoice i : bus.invoices(from, to)) invModel.addRow(new Object[]{i.getInvoiceId(), f.format(i.getCreatedAt()),
                    i.getEmployeeName(), i.getCustomerName() == null ? "Khách vãng lai" : i.getCustomerName(),
                    UIUtil.money(i.getDiscount()), UIUtil.money(i.getTotal())});
            lowModel.setRowCount(0);
            BookBUS.getInstance().load();
            for (Book b : BookBUS.getInstance().lowStock(10)) lowModel.addRow(new Object[]{b.getBookId(), b.getTitle(), b.getQuantity()});
        });
    }
}
