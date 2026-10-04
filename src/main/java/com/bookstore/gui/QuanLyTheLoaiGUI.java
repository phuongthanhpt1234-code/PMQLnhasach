package com.bookstore.gui;

import com.bookstore.bus.CategoryBUS;
import com.bookstore.model.Category;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class QuanLyTheLoaiGUI extends CrudPanel {
    private final CategoryBUS bus = new CategoryBUS();
    private final JTextField txtId = new JTextField(), txtName = new JTextField();

    public QuanLyTheLoaiGUI() {
        super(new String[]{"Mã thể loại", "Tên thể loại"});
        txtId.setEditable(false);
        txtId.setText("(tự động)");
        addField("Mã thể loại:", txtId);
        addField("Tên thể loại:", txtName);
        init();
    }

    @Override protected List<Object[]> loadRows(String k) {
        List<Object[]> rows = new ArrayList<>();
        for (Category c : bus.search(k)) rows.add(new Object[]{c.getCategoryId(), c.getCategoryName()});
        return rows;
    }

    @Override protected void fillForm(String id) {
        Category c = bus.getById(id);
        if (c != null) { txtId.setText(c.getCategoryId()); txtName.setText(c.getCategoryName()); }
    }

    @Override protected void clearForm() { txtId.setText("(tự động)"); txtName.setText(""); }

    @Override protected void onAdd() { bus.add(new Category(null, txtName.getText())); }
    @Override protected void onUpdate(String id) { bus.update(new Category(id, txtName.getText())); }
    @Override protected void onDelete(String id) { bus.delete(id); }
}
