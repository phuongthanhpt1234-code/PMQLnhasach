package com.bookstore.bus;

import com.bookstore.dao.EmployeeDAO;
import com.bookstore.model.Employee;
import com.bookstore.util.AppException;
import com.bookstore.util.IdUtil;
import com.bookstore.util.PasswordUtil;

import java.util.List;
import java.util.stream.Collectors;

public class EmployeeBUS {
    private final EmployeeDAO dao = new EmployeeDAO();

    /** Đăng nhập; trả về nhân viên nếu đúng, ném AppException nếu sai hoặc tài khoản bị khóa. */
    public Employee login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty())
            throw new AppException("Vui lòng nhập tên đăng nhập và mật khẩu.");
        Employee e = dao.selectByUsername(username.trim());
        if (e == null || !e.getPassword().equals(PasswordUtil.hash(password)))
            throw new AppException("Sai tên đăng nhập hoặc mật khẩu.");
        if (!e.isActive()) throw new AppException("Tài khoản đã bị khóa.");
        return e;
    }

    public List<Employee> getAll() { return dao.selectAll(); }
    public Employee getById(String id) { return dao.selectById(id); }

    public List<Employee> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return getAll().stream().filter(e -> k.isEmpty() || e.getName().toLowerCase().contains(k)
                || e.getUsername().toLowerCase().contains(k) || e.getEmployeeId().toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    private void validate(Employee e) {
        if (e.getName() == null || e.getName().isBlank()) throw new AppException("Tên nhân viên không được để trống.");
        if (e.getUsername() == null || !e.getUsername().matches("[A-Za-z0-9_.]{3,30}"))
            throw new AppException("Tên đăng nhập gồm 3-30 ký tự chữ/số/_/. không dấu.");
    }

    public void add(Employee e, String rawPassword) {
        validate(e);
        if (rawPassword == null || rawPassword.length() < 6) throw new AppException("Mật khẩu phải có ít nhất 6 ký tự.");
        e.setEmployeeId(IdUtil.next("NV", 3, getAll().stream().map(Employee::getEmployeeId).collect(Collectors.toList())));
        e.setPassword(PasswordUtil.hash(rawPassword));
        dao.insert(e);
    }

    /** rawPassword rỗng = giữ nguyên mật khẩu cũ. */
    public void update(Employee e, String rawPassword, String currentUserId) {
        validate(e);
        if (e.getEmployeeId().equals(currentUserId) && (!e.isActive() || !e.isAdmin()))
            throw new AppException("Không thể khóa hoặc hạ quyền chính tài khoản đang đăng nhập.");
        boolean change = rawPassword != null && !rawPassword.isEmpty();
        if (change) {
            if (rawPassword.length() < 6) throw new AppException("Mật khẩu phải có ít nhất 6 ký tự.");
            e.setPassword(PasswordUtil.hash(rawPassword));
        }
        dao.update(e, change);
    }

    public void delete(String id, String currentUserId) {
        if (id.equals(currentUserId)) throw new AppException("Không thể xóa chính tài khoản đang đăng nhập.");
        try { dao.delete(id); }
        catch (AppException ex) {
            throw new AppException("Nhân viên đã lập hóa đơn, không thể xóa. Hãy khóa tài khoản thay vì xóa.");
        }
    }
}
