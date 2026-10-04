package com.bookstore.gui;

import com.bookstore.bus.BookBUS;
import com.bookstore.bus.CustomerBUS;
import com.bookstore.bus.InvoiceBUS;
import com.bookstore.model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Giao diện POS: chọn sách -> giỏ hàng -> chọn khách hàng -> thanh toán và in hóa đơn. */
public class QuanLyBanHangGUI extends JPanel implements Refreshable {
    private final BookBUS bookBUS = BookBUS.getInstance();
    private final CustomerBUS customerBUS = new CustomerBUS();
    private final InvoiceBUS invoiceBUS = new InvoiceBUS();
    private final Employee employee;
    private final List<InvoiceDetail> cart = new ArrayList<>();

    private final JTextField txtSearch = new JTextField(16);
    private final DefaultTableModel bookModel = new DefaultTableModel(new String[]{"Mã", "Tên sách", "Tác giả", "Giá", "Tồn"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable bookTable = new JTable(bookModel);
    private final DefaultTableModel cartModel = new DefaultTableModel(new String[]{"Mã", "Tên sách", "SL", "Đơn giá", "Thành tiền"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);
    private final JSpinner spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JComboBox<Object> cboCustomer = new JComboBox<>();
    private final JCheckBox chkPoints = new JCheckBox("Dùng điểm tích lũy (1 điểm = 1.000 đ, tối đa 50%)");
    private final JLabel lblSub = new JLabel("0 đ"), lblDisc = new JLabel("0 đ"), lblTotal = new JLabel("0 đ");
    private List<Customer> customers = new ArrayList<>();

    public QuanLyBanHangGUI(Employee employee) {
        super(new BorderLayout(10, 10));
        this.employee = employee;
        setBorder(new EmptyBorder(8, 8, 8, 8));
        UIUtil.styleTable(bookTable);
        UIUtil.styleTable(cartTable);
        UIUtil.alignRight(bookTable, 3, 4);
        UIUtil.alignRight(cartTable, 2, 3, 4);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildLeft(), buildRight());
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);
        reload();
    }

    private JPanel buildLeft() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Chọn sách"));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnFind = UIUtil.button("Tìm", UIUtil.PRIMARY);
        top.add(new JLabel("Tên / tác giả / mã:"));
        top.add(txtSearch);
        top.add(btnFind);
        btnFind.addActionListener(e -> loadBooks());
        txtSearch.addActionListener(e -> loadBooks());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnAdd = UIUtil.button("Thêm vào giỏ", UIUtil.SUCCESS);
        bottom.add(new JLabel("Số lượng:"));
        bottom.add(spnQty);
        bottom.add(btnAdd);
        btnAdd.addActionListener(e -> UIUtil.run(this, () -> addToCart((int) spnQty.getValue())));
        bookTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) UIUtil.run(QuanLyBanHangGUI.this, () -> addToCart(1));
            }
        });

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(bookTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildRight() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Giỏ hàng & thanh toán"));

        JPanel cartBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnQty = UIUtil.button("Đổi số lượng", UIUtil.PRIMARY);
        JButton btnDel = UIUtil.button("Xóa dòng", UIUtil.DANGER);
        JButton btnClear = UIUtil.button("Xóa giỏ", UIUtil.NEUTRAL);
        cartBtns.add(btnQty); cartBtns.add(btnDel); cartBtns.add(btnClear);
        btnQty.addActionListener(e -> UIUtil.run(this, this::changeQty));
        btnDel.addActionListener(e -> {
            int r = cartTable.getSelectedRow();
            if (r >= 0) { cart.remove(cartTable.convertRowIndexToModel(r)); refreshCart(); }
        });
        btnClear.addActionListener(e -> { cart.clear(); refreshCart(); });

        JPanel pay = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; pay.add(new JLabel("Khách hàng:"), g);
        g.gridx = 1; g.weightx = 1; pay.add(cboCustomer, g);
        g.gridx = 0; g.gridy = 1; g.gridwidth = 2; pay.add(chkPoints, g);
        g.gridwidth = 1; g.weightx = 0;
        g.gridy = 2; g.gridx = 0; pay.add(new JLabel("Tạm tính:"), g);
        g.gridx = 1; pay.add(lblSub, g);
        g.gridy = 3; g.gridx = 0; pay.add(new JLabel("Giảm giá:"), g);
        g.gridx = 1; pay.add(lblDisc, g);
        g.gridy = 4; g.gridx = 0; JLabel t = new JLabel("THÀNH TIỀN:"); t.setFont(t.getFont().deriveFont(Font.BOLD, 16f)); pay.add(t, g);
        g.gridx = 1; lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 18f)); lblTotal.setForeground(UIUtil.DANGER); pay.add(lblTotal, g);
        JButton btnPay = UIUtil.button("THANH TOÁN & IN HÓA ĐƠN", UIUtil.SUCCESS);
        btnPay.setFont(btnPay.getFont().deriveFont(Font.BOLD, 14f));
        g.gridy = 5; g.gridx = 0; g.gridwidth = 2; pay.add(btnPay, g);
        btnPay.addActionListener(e -> UIUtil.run(this, this::pay));
        cboCustomer.addActionListener(e -> refreshTotals());
        chkPoints.addActionListener(e -> refreshTotals());

        p.add(cartBtns, BorderLayout.NORTH);
        p.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        p.add(pay, BorderLayout.SOUTH);
        return p;
    }

    private void loadBooks() {
        UIUtil.run(this, () -> {
            bookModel.setRowCount(0);
            for (Book b : bookBUS.search(txtSearch.getText(), null))
                bookModel.addRow(new Object[]{b.getBookId(), b.getTitle(), b.getAuthor(), UIUtil.money(b.getPrice()), b.getQuantity()});
        });
    }

    private void loadCustomers() {
        Object old = cboCustomer.getSelectedItem();
        cboCustomer.removeAllItems();
        cboCustomer.addItem("Khách vãng lai");
        customers = customerBUS.getAll();
        for (Customer c : customers) cboCustomer.addItem(c);
        if (old instanceof Customer) {
            for (Customer c : customers) if (c.getCustomerId().equals(((Customer) old).getCustomerId())) cboCustomer.setSelectedItem(c);
        }
    }

    private Customer selectedCustomer() {
        Object o = cboCustomer.getSelectedItem();
        return o instanceof Customer ? (Customer) o : null;
    }

    private void addToCart(int qty) {
        int r = bookTable.getSelectedRow();
        if (r < 0) throw new com.bookstore.util.AppException("Vui lòng chọn một cuốn sách trong danh sách.");
        String id = String.valueOf(bookModel.getValueAt(bookTable.convertRowIndexToModel(r), 0));
        Book b = bookBUS.getById(id);
        InvoiceDetail line = cart.stream().filter(d -> d.getBookId().equals(id)).findFirst().orElse(null);
        int newQty = (line == null ? 0 : line.getQuantity()) + qty;
        invoiceBUS.checkStock(id, newQty);
        if (line == null) cart.add(new InvoiceDetail(id, b.getTitle(), qty, b.getPrice()));
        else line.setQuantity(newQty);
        refreshCart();
    }

    private void changeQty() {
        int r = cartTable.getSelectedRow();
        if (r < 0) throw new com.bookstore.util.AppException("Vui lòng chọn dòng trong giỏ hàng.");
        InvoiceDetail d = cart.get(cartTable.convertRowIndexToModel(r));
        String s = JOptionPane.showInputDialog(this, "Số lượng mới cho '" + d.getBookTitle() + "':", d.getQuantity());
        if (s == null) return;
        int q = UIUtil.parseInt(s, "Số lượng");
        if (q <= 0) throw new com.bookstore.util.AppException("Số lượng phải lớn hơn 0.");
        invoiceBUS.checkStock(d.getBookId(), q);
        d.setQuantity(q);
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (InvoiceDetail d : cart)
            cartModel.addRow(new Object[]{d.getBookId(), d.getBookTitle(), d.getQuantity(), UIUtil.money(d.getUnitPrice()), UIUtil.money(d.getAmount())});
        refreshTotals();
    }

    private void refreshTotals() {
        double sub = invoiceBUS.subtotal(cart);
        double disc = invoiceBUS.discount(sub, selectedCustomer(), chkPoints.isSelected());
        lblSub.setText(UIUtil.money(sub));
        lblDisc.setText(UIUtil.money(disc));
        lblTotal.setText(UIUtil.money(sub - disc));
    }

    private void pay() {
        if (cart.isEmpty()) throw new com.bookstore.util.AppException("Giỏ hàng đang trống.");
        if (!UIUtil.confirm(this, "Xác nhận thanh toán " + lblTotal.getText() + "?")) return;
        Invoice inv = invoiceBUS.checkout(employee, selectedCustomer(), new ArrayList<>(cart), chkPoints.isSelected());
        cart.clear();
        chkPoints.setSelected(false);
        reload();
        UIUtil.showReceipt(this, invoiceBUS.buildReceipt(inv));
    }

    @Override public void reload() {
        UIUtil.run(this, () -> {
            bookBUS.load();
            loadBooks();
            loadCustomers();
            refreshCart();
        });
    }
}
