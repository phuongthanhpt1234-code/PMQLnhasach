package com.bookstore.gui;

import com.bookstore.bus.CustomerBUS;
import com.bookstore.model.Customer;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class QuanLyKhachHangGUI extends CrudPanel {
    private final CustomerBUS bus = new CustomerBUS();
    private final JTextField txtId = new JTextField(), txtName = new JTextField(),
            txtPhone = new JTextField(), txtPoints = new JTextField("0");

    public QuanLyKhachHangGUI() {
        super(new String[]{"Mã KH", "Họ tên", "Số điện thoại", "Điểm tích lũy"});
        txtId.setEditable(false);
        txtId.setText("(tự động)");
        addField("Mã KH:", txtId);
        addField("Họ tên:", txtName);
        addField("Điện thoại:", txtPhone);
        addField("Điểm:", txtPoints);
        init();
    }

    private Customer fromForm(String id) {
        return new Customer(id, txtName.getText().trim(), txtPhone.getText().trim(),
                UIUtil.parseInt(txtPoints.getText(), "Điểm tích lũy"));
    }

    @Override protected List<Object[]> loadRows(String k) {
        List<Object[]> rows = new ArrayList<>();
        for (Customer c : bus.search(k)) rows.add(new Object[]{c.getCustomerId(), c.getName(),
                c.getPhone() == null ? "" : c.getPhone(), c.getPoints()});
        return rows;
    }

    @Override protected void fillForm(String id) {
        Customer c = bus.getById(id);
        if (c == null) return;
        txtId.setText(c.getCustomerId()); txtName.setText(c.getName());
        txtPhone.setText(c.getPhone() == null ? "" : c.getPhone()); txtPoints.setText(String.valueOf(c.getPoints()));
    }

    @Override protected void clearForm() {
        txtId.setText("(tự động)"); txtName.setText(""); txtPhone.setText(""); txtPoints.setText("0");
    }

    @Override protected void onAdd() { bus.add(fromForm(null)); }
    @Override protected void onUpdate(String id) { bus.update(fromForm(id)); }
    @Override protected void onDelete(String id) { bus.delete(id); }
}
