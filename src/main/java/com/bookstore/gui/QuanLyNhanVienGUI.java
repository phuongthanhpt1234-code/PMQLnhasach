package com.bookstore.gui;

import com.bookstore.bus.EmployeeBUS;
import com.bookstore.model.Employee;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class QuanLyNhanVienGUI extends CrudPanel {
    private final EmployeeBUS bus = new EmployeeBUS();
    private final Employee current;
    private final JTextField txtId = new JTextField(), txtName = new JTextField(), txtUser = new JTextField();
    private final JPasswordField txtPass = new JPasswordField();
    private final JComboBox<String> cboRole = new JComboBox<>(new String[]{"Nhân viên", "Quản trị"});
    private final JComboBox<String> cboStatus = new JComboBox<>(new String[]{"Hoạt động", "Đã khóa"});

    public QuanLyNhanVienGUI(Employee current) {
        super(new String[]{"Mã NV", "Họ tên", "Chức vụ", "Tên đăng nhập", "Trạng thái"});
        this.current = current;
        txtId.setEditable(false);
        txtId.setText("(tự động)");
        addField("Mã NV:", txtId);
        addField("Họ tên:", txtName);
        addField("Chức vụ:", cboRole);
        addField("Tên đăng nhập:", txtUser);
        addField("Mật khẩu:", txtPass);
        addField("Trạng thái:", cboStatus);
        init();
    }

    private static String roleText(String role) { return Employee.ADMIN.equals(role) ? "Quản trị" : "Nhân viên"; }

    private Employee fromForm(String id) {
        return new Employee(id, txtName.getText().trim(),
                cboRole.getSelectedIndex() == 1 ? Employee.ADMIN : Employee.STAFF,
                txtUser.getText().trim(), null, cboStatus.getSelectedIndex() == 0);
    }

    @Override protected List<Object[]> loadRows(String k) {
        List<Object[]> rows = new ArrayList<>();
        for (Employee e : bus.search(k)) rows.add(new Object[]{e.getEmployeeId(), e.getName(), roleText(e.getRole()),
                e.getUsername(), e.isActive() ? "Hoạt động" : "Đã khóa"});
        return rows;
    }

    @Override protected void fillForm(String id) {
        Employee e = bus.getById(id);
        if (e == null) return;
        txtId.setText(e.getEmployeeId()); txtName.setText(e.getName()); txtUser.setText(e.getUsername());
        cboRole.setSelectedIndex(e.isAdmin() ? 1 : 0);
        cboStatus.setSelectedIndex(e.isActive() ? 0 : 1);
        txtPass.setText("");
    }

    @Override protected void clearForm() {
        txtId.setText("(tự động)"); txtName.setText(""); txtUser.setText(""); txtPass.setText("");
        cboRole.setSelectedIndex(0); cboStatus.setSelectedIndex(0);
    }

    @Override protected void onAdd() { bus.add(fromForm(null), new String(txtPass.getPassword())); }

    /** Để trống ô mật khẩu = giữ nguyên mật khẩu cũ. */
    @Override protected void onUpdate(String id) {
        bus.update(fromForm(id), new String(txtPass.getPassword()), current.getEmployeeId());
    }

    @Override protected void onDelete(String id) { bus.delete(id, current.getEmployeeId()); }
}
