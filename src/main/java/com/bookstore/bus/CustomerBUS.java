package com.bookstore.bus;

import com.bookstore.dao.CustomerDAO;
import com.bookstore.model.Customer;
import com.bookstore.util.AppException;
import com.bookstore.util.IdUtil;

import java.util.List;
import java.util.stream.Collectors;

public class CustomerBUS {
    private final CustomerDAO dao = new CustomerDAO();

    public List<Customer> getAll() { return dao.selectAll(); }
    public Customer getById(String id) { return dao.selectById(id); }

    public List<Customer> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return getAll().stream().filter(c -> k.isEmpty() || c.getName().toLowerCase().contains(k)
                || (c.getPhone() != null && c.getPhone().contains(k))
                || c.getCustomerId().toLowerCase().contains(k)).collect(Collectors.toList());
    }

    private void validate(Customer c) {
        if (c.getName() == null || c.getName().isBlank()) throw new AppException("Tên khách hàng không được để trống.");
        if (c.getPhone() != null && !c.getPhone().isBlank() && !c.getPhone().matches("0\\d{9,10}"))
            throw new AppException("Số điện thoại không hợp lệ (bắt đầu bằng 0, gồm 10-11 chữ số).");
        if (c.getPoints() < 0) throw new AppException("Điểm tích lũy không được âm.");
    }

    public void add(Customer c) {
        validate(c);
        c.setCustomerId(IdUtil.next("KH", 3, getAll().stream().map(Customer::getCustomerId).collect(Collectors.toList())));
        dao.insert(c);
    }

    public void update(Customer c) { validate(c); dao.update(c); }
    public void delete(String id) { dao.delete(id); }
}
