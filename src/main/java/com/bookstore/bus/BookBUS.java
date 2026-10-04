package com.bookstore.bus;

import com.bookstore.dao.BookDAO;
import com.bookstore.model.Book;
import com.bookstore.util.AppException;
import com.bookstore.util.CsvUtil;
import com.bookstore.util.IdUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Nghiệp vụ sách: cache ArrayList<Book> trong bộ nhớ, kiểm tra hợp lệ, lọc & tìm kiếm. */
public class BookBUS {
    private static final BookBUS INSTANCE = new BookBUS();
    public static BookBUS getInstance() { return INSTANCE; }

    private final BookDAO dao = new BookDAO();
    private ArrayList<Book> cache;

    private BookBUS() {}

    /** Nạp lại toàn bộ dữ liệu sách từ CSDL vào cache. */
    public synchronized void load() { cache = new ArrayList<>(dao.selectAll()); }

    public synchronized List<Book> getAll() {
        if (cache == null) load();
        return new ArrayList<>(cache);
    }

    public Book getById(String id) { return getAll().stream().filter(b -> b.getBookId().equals(id)).findFirst().orElse(null); }

    /** Lọc theo thể loại (null/rỗng = tất cả) và tìm theo tên sách hoặc tác giả. */
    public List<Book> search(String keyword, String categoryId) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        return getAll().stream()
                .filter(b -> categoryId == null || categoryId.isEmpty() || categoryId.equals(b.getCategoryId()))
                .filter(b -> k.isEmpty()
                        || b.getTitle().toLowerCase().contains(k)
                        || (b.getAuthor() != null && b.getAuthor().toLowerCase().contains(k))
                        || b.getBookId().toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    public List<Book> lowStock(int threshold) {
        return getAll().stream().filter(b -> b.getQuantity() <= threshold).collect(Collectors.toList());
    }

    public String nextId() {
        return IdUtil.next("S", 3, getAll().stream().map(Book::getBookId).collect(Collectors.toList()));
    }

    private void validate(Book b, boolean isNew) {
        if (b.getTitle() == null || b.getTitle().isBlank()) throw new AppException("Tên sách không được để trống.");
        if (b.getPrice() <= 0) throw new AppException("Giá bán phải lớn hơn 0.");
        if (b.getQuantity() < 0) throw new AppException("Số lượng tồn không được âm.");
        if (isNew && getById(b.getBookId()) != null) throw new AppException("Mã sách '" + b.getBookId() + "' đã tồn tại.");
    }

    public void add(Book b) {
        if (b.getBookId() == null || b.getBookId().isBlank()) b.setBookId(nextId());
        validate(b, true);
        dao.insert(b);
        load();
    }

    public void update(Book b) {
        validate(b, false);
        if (dao.update(b) == 0) throw new AppException("Không tìm thấy sách cần cập nhật.");
        load();
    }

    public void delete(String bookId) {
        dao.delete(bookId);
        load();
    }

    /** Nhập từ CSV: tên sách, tác giả, mã thể loại, giá, số lượng, nhà xuất bản. Trả về báo cáo kết quả. */
    public String importCsv(File file) {
        List<String[]> rows;
        try { rows = CsvUtil.read(file); }
        catch (IOException e) { throw new AppException("Không đọc được file: " + e.getMessage()); }
        int ok = 0, fail = 0;
        StringBuilder err = new StringBuilder();
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            if (i == 0 && r.length > 3 && !r[3].replaceAll("[^0-9]", "").equals(r[3].trim())) continue; // dòng tiêu đề
            try {
                if (r.length < 5) throw new AppException("thiếu cột (cần ít nhất 5 cột)");
                Book b = new Book(null, r[0], r[1], r[2].isBlank() ? null : r[2],
                        Double.parseDouble(r[3].replace(".", "").replace(",", "")),
                        Integer.parseInt(r[4]), r.length > 5 ? r[5] : "");
                add(b);
                ok++;
            } catch (RuntimeException ex) {
                fail++;
                if (fail <= 5) err.append("\n - Dòng ").append(i + 1).append(": ").append(ex.getMessage());
            }
        }
        return "Nhập thành công " + ok + " sách, lỗi " + fail + " dòng." + err;
    }

    public void exportCsv(File file, List<Book> books) {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Tên sách", "Tác giả", "Mã thể loại", "Giá", "Số lượng", "Nhà xuất bản"});
        for (Book b : books) rows.add(new String[]{b.getTitle(), b.getAuthor(), b.getCategoryId(),
                String.valueOf((long) b.getPrice()), String.valueOf(b.getQuantity()), b.getPublisher()});
        try { CsvUtil.write(file, rows); }
        catch (IOException e) { throw new AppException("Không ghi được file: " + e.getMessage()); }
    }
}
