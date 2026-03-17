package com.lms.web.repo;

import com.lms.web.model.Book;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BookRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Book> MAPPER = (rs, rowNum) -> {
        Book b = new Book();
        b.setId(rs.getInt("id"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setIsbn(rs.getString("isbn"));
        b.setCategory(rs.getString("category"));
        b.setTotalCopies(rs.getInt("total_copies"));
        b.setAvailableCopies(rs.getInt("available_copies"));
        return b;
    };

    public BookRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Book> findAll() {
        return jdbc.query("SELECT * FROM books ORDER BY title", MAPPER);
    }

    public List<Book> findAvailable() {
        return jdbc.query("SELECT * FROM books WHERE available_copies > 0 ORDER BY title", MAPPER);
    }

    public List<Book> search(String query) {
        String like = "%" + query + "%";
        return jdbc.query(
            "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR isbn LIKE ? OR category LIKE ? ORDER BY title",
            MAPPER, like, like, like, like);
    }

    public Book findById(int id) {
        List<Book> rows = jdbc.query("SELECT * FROM books WHERE id=?", MAPPER, id);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    public int countAll() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM books", Integer.class);
        return count == null ? 0 : count;
    }

    public void insert(Book b) {
        jdbc.update(
            "INSERT INTO books(title,author,isbn,category,total_copies,available_copies) VALUES (?,?,?,?,?,?)",
            b.getTitle(), b.getAuthor(), b.getIsbn(), b.getCategory(), b.getTotalCopies(), b.getTotalCopies());
    }

    public boolean update(Book b) {
        Book existing = findById(b.getId());
        if (existing == null) {
            return false;
        }
        int issued = existing.getTotalCopies() - existing.getAvailableCopies();
        int newAvailable = Math.max(0, b.getTotalCopies() - issued);
        return jdbc.update(
            "UPDATE books SET title=?,author=?,isbn=?,category=?,total_copies=?,available_copies=? WHERE id=?",
            b.getTitle(), b.getAuthor(), b.getIsbn(), b.getCategory(), b.getTotalCopies(), newAvailable, b.getId()) > 0;
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM books WHERE id=?", id) > 0;
    }
}
