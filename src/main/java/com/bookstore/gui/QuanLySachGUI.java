package com.bookstore.gui;

import com.bookstore.bus.BookBUS;
import com.bookstore.bus.CategoryBUS;
import com.bookstore.model.Book;
import com.bookstore.model.Category;

import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class QuanLySachGUI extends CrudPanel {
    private static final String ALL = "Tất cả thể loại";
    private final BookBUS bus = BookBUS.getInstance();
    private final CategoryBUS categoryBUS = new CategoryBUS();

    private final JTextField txtId = new JTextField(), txtTitle = new JTextField(), txtAuthor = new JTextField(),
            txtPrice = new JTextField(), txtQty = new JTextField("0"), txtPublisher = new JTextField();
    private final JComboBox<Object> cboCategory = new JComboBox<>();   // trong form
    private final JComboBox<Object> cboFilter = new JComboBox<>();     // trên thanh lọc

    public QuanLySachGUI() {
        super(new String[]{"Mã sách", "Tên sách", "Tác giả", "Thể loại", "Giá bán", "Tồn kho", "Nhà xuất bản"});
        txtId.setEditable(false);
        txtId.setText("(tự động)");
        addField("Mã sách:", txtId);
        addField("Tên sách:", txtTitle);
        addField("Tác giả:", txtAuthor);
        addField("Thể loại:", cboCategory);
        addField("Giá bán (đ):", txtPrice);
        addField("Số lượng:", txtQty);
        addField("Nhà xuất bản:", txtPublisher);

        toolbar.add(cboFilter);
        cboFilter.addActionListener(e -> refresh());
        JButton imp = UIUtil.button("Import CSV", UIUtil.NEUTRAL);
        JButton exp = UIUtil.button("Export CSV", UIUtil.NEUTRAL);
        imp.addActionListener(e -> UIUtil.run(this, this::importCsv));
        exp.addActionListener(e -> UIUtil.run(this, this::exportCsv));
        toolbar.add(imp);
        toolbar.add(exp);

        loadCategories();
        UIUtil.alignRight(table, 4, 5);
        init();
    }

    private void loadCategories() {
        Object selForm = cboCategory.getSelectedItem(), selFilter = cboFilter.getSelectedItem();
        cboCategory.removeAllItems();
        cboFilter.removeAllItems();
        cboFilter.addItem(ALL);
        for (Category c : categoryBUS.getAll()) {
            cboCategory.addItem(new UIUtil.Item(c.getCategoryId(), c.getCategoryName()));
            cboFilter.addItem(new UIUtil.Item(c.getCategoryId(), c.getCategoryName()));
        }
        selectItem(cboCategory, selForm);
        selectItem(cboFilter, selFilter);
    }

    private static void selectItem(JComboBox<Object> cbo, Object old) {
        if (old instanceof UIUtil.Item) selectById(cbo, ((UIUtil.Item) old).id);
    }

    private static void selectById(JComboBox<Object> cbo, String id) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            Object o = cbo.getItemAt(i);
            if (o instanceof UIUtil.Item && ((UIUtil.Item) o).id.equals(id)) { cbo.setSelectedIndex(i); return; }
        }
        if (cbo.getItemCount() > 0) cbo.setSelectedIndex(0);
    }

    private String filterId() {
        Object o = cboFilter.getSelectedItem();
        return o instanceof UIUtil.Item ? ((UIUtil.Item) o).id : null;
    }

    private Book fromForm(String id) {
        Object cat = cboCategory.getSelectedItem();
        return new Book(id, txtTitle.getText().trim(), txtAuthor.getText().trim(),
                cat instanceof UIUtil.Item ? ((UIUtil.Item) cat).id : null,
                UIUtil.parseMoney(txtPrice.getText(), "Giá bán"),
                UIUtil.parseInt(txtQty.getText(), "Số lượng"), txtPublisher.getText().trim());
    }

    @Override protected List<Object[]> loadRows(String keyword) {
        List<Object[]> rows = new ArrayList<>();
        for (Book b : bus.search(keyword, filterId())) rows.add(new Object[]{b.getBookId(), b.getTitle(), b.getAuthor(),
                b.getCategoryName() == null ? "" : b.getCategoryName(), UIUtil.money(b.getPrice()), b.getQuantity(), b.getPublisher()});
        return rows;
    }

    @Override protected void fillForm(String id) {
        Book b = bus.getById(id);
        if (b == null) return;
        txtId.setText(b.getBookId()); txtTitle.setText(b.getTitle()); txtAuthor.setText(b.getAuthor());
        selectById(cboCategory, b.getCategoryId());
        txtPrice.setText(String.valueOf((long) b.getPrice())); txtQty.setText(String.valueOf(b.getQuantity()));
        txtPublisher.setText(b.getPublisher());
    }

    @Override protected void clearForm() {
        txtId.setText("(tự động)"); txtTitle.setText(""); txtAuthor.setText(""); txtPrice.setText("");
        txtQty.setText("0"); txtPublisher.setText("");
        if (cboCategory.getItemCount() > 0) cboCategory.setSelectedIndex(0);
    }

    @Override protected void onAdd() { bus.add(fromForm(null)); }
    @Override protected void onUpdate(String id) { bus.update(fromForm(id)); }
    @Override protected void onDelete(String id) { bus.delete(id); }

    private void importCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Chọn file CSV (Tên sách, Tác giả, Mã thể loại, Giá, Số lượng, NXB)");
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String report = bus.importCsv(fc.getSelectedFile());
        refresh();
        UIUtil.info(this, report);
    }

    private void exportCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("danhsach_sach.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        bus.exportCsv(fc.getSelectedFile(), bus.search(txtSearch.getText(), filterId()));
        UIUtil.info(this, "Đã xuất file: " + fc.getSelectedFile().getAbsolutePath());
    }

    @Override public void reload() {
        UIUtil.run(this, () -> { bus.load(); loadCategories(); refresh(); });
    }
}
