package com.bookstore.bus;

import com.bookstore.dao.CategoryDAO;
import com.bookstore.model.Category;
import com.bookstore.util.AppException;
import com.bookstore.util.IdUtil;

import java.util.List;
import java.util.stream.Collectors;

public class CategoryBUS {
    private final CategoryDAO dao = new CategoryDAO();

    public List<Category> getAll() { return dao.selectAll(); }

    public Category getById(String id) { return getAll().stream().filter(c -> c.getCategoryId().equals(id)).findFirst().orElse(null); }

    public List<Category> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return getAll().stream().filter(c -> k.isEmpty() || c.getCategoryName().toLowerCase().contains(k)
                || c.getCategoryId().toLowerCase().contains(k)).collect(Collectors.toList());
    }

    private void validate(Category c) {
        if (c.getCategoryName() == null || c.getCategoryName().isBlank()) throw new AppException("Tên thể loại không được để trống.");
    }

    public void add(Category c) {
        validate(c);
        c.setCategoryId(IdUtil.next("TL", 3, getAll().stream().map(Category::getCategoryId).collect(Collectors.toList())));
        c.setCategoryName(c.getCategoryName().trim());
        dao.insert(c);
    }

    public void update(Category c) { validate(c); c.setCategoryName(c.getCategoryName().trim()); dao.update(c); }

    public void delete(String id) { dao.delete(id); }
}
