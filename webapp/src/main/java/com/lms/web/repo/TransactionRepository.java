package com.lms.web.repo;

import com.lms.web.model.LoanTransaction;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TransactionRepository {

    private final JdbcTemplate jdbc;

    private static final String JOIN_SQL =
        "SELECT t.id, t.book_id, t.member_id, b.title AS book_title, m.name AS member_name, " +
        "t.issue_date, t.due_date, t.return_date, t.fine_amount, t.status " +
        "FROM transactions t " +
        "JOIN books b ON b.id=t.book_id " +
        "JOIN members m ON m.id=t.member_id ";

    private static final RowMapper<LoanTransaction> MAPPER = (rs, rowNum) -> {
        LoanTransaction t = new LoanTransaction();
        t.setId(rs.getInt("id"));
        t.setBookId(rs.getInt("book_id"));
        t.setMemberId(rs.getInt("member_id"));
        t.setBookTitle(rs.getString("book_title"));
        t.setMemberName(rs.getString("member_name"));
        t.setIssueDate(rs.getString("issue_date"));
        t.setDueDate(rs.getString("due_date"));
        t.setReturnDate(rs.getString("return_date"));
        t.setFineAmount(rs.getDouble("fine_amount"));
        t.setStatus(rs.getString("status"));
        return t;
    };

    public TransactionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<LoanTransaction> findAll() {
        return jdbc.query(JOIN_SQL + "ORDER BY t.id DESC", MAPPER);
    }

    public List<LoanTransaction> findIssued() {
        return jdbc.query(JOIN_SQL + "WHERE t.status='ISSUED' ORDER BY t.due_date", MAPPER);
    }

    public List<LoanTransaction> findReturned() {
        return jdbc.query(JOIN_SQL + "WHERE t.status='RETURNED' ORDER BY t.id DESC", MAPPER);
    }

    public List<LoanTransaction> findOverdue(String today) {
        return jdbc.query(JOIN_SQL + "WHERE t.status='ISSUED' AND t.due_date < ? ORDER BY t.due_date", MAPPER, today);
    }

    public LoanTransaction findById(int id) {
        List<LoanTransaction> rows = jdbc.query(JOIN_SQL + "WHERE t.id=?", MAPPER, id);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    public int countActiveIssued() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM transactions WHERE status='ISSUED'", Integer.class);
        return count == null ? 0 : count;
    }

    public int countOverdue(String today) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM transactions WHERE status='ISSUED' AND due_date < ?",
            Integer.class, today);
        return count == null ? 0 : count;
    }

    public boolean decreaseAvailableBook(int bookId) {
        return jdbc.update("UPDATE books SET available_copies=available_copies-1 WHERE id=? AND available_copies > 0", bookId) > 0;
    }

    public void increaseAvailableBook(int bookId) {
        jdbc.update("UPDATE books SET available_copies=available_copies+1 WHERE id=?", bookId);
    }

    public void createIssue(int bookId, int memberId, String issueDate, String dueDate) {
        jdbc.update("INSERT INTO transactions(book_id,member_id,issue_date,due_date,status) VALUES (?,?,?,?, 'ISSUED')",
            bookId, memberId, issueDate, dueDate);
    }

    public boolean closeIssue(int transactionId, String returnDate, double fineAmount) {
        return jdbc.update("UPDATE transactions SET return_date=?,fine_amount=?,status='RETURNED' WHERE id=?",
            returnDate, fineAmount, transactionId) > 0;
    }
}
