package com.lms.dao;

import com.lms.db.DatabaseManager;
import com.lms.model.Transaction;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public static final double FINE_PER_DAY  = 2.0;   // Rs. 2 per day
    public static final int    LOAN_DAYS     = 14;     // default loan period

    private static final DateTimeFormatter DATE_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String JOIN_SQL =
        "SELECT t.id, t.book_id, t.member_id, b.title, m.name, " +
        "t.issue_date, t.due_date, t.return_date, t.fine_amount, t.status " +
        "FROM transactions t " +
        "JOIN books   b ON t.book_id   = b.id " +
        "JOIN members m ON t.member_id = m.id ";

    private final Connection conn;

    public TransactionDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ------------------------------------------------------------- ISSUE BOOK

    /**
     * Issues a book to a member inside a single SQL transaction.
     * Returns false if no copy is available.
     */
    public boolean issueBook(int bookId, int memberId, String dueDate) {
        String today  = LocalDate.now().format(DATE_FMT);
        String decSql = "UPDATE books SET available_copies = available_copies - 1 " +
                        "WHERE id = ? AND available_copies > 0";
        String insSql = "INSERT INTO transactions " +
                        "(book_id,member_id,issue_date,due_date,status) VALUES (?,?,?,?,'ISSUED')";
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement dec = conn.prepareStatement(decSql)) {
                dec.setInt(1, bookId);
                if (dec.executeUpdate() == 0) {
                    conn.rollback();
                    return false; // no available copy
                }
            }

            try (PreparedStatement ins = conn.prepareStatement(insSql)) {
                ins.setInt(1, bookId);
                ins.setInt(2, memberId);
                ins.setString(3, today);
                ins.setString(4, dueDate);
                ins.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            e.printStackTrace();
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    // ------------------------------------------------------------ RETURN BOOK

    /**
     * Returns a book, calculates fine if overdue, updates the transaction and
     * increments book's available_copies — all in one SQL transaction.
     */
    public boolean returnBook(int transactionId) {
        Transaction t = getById(transactionId);
        if (t == null || !"ISSUED".equals(t.getStatus())) return false;

        String today = LocalDate.now().format(DATE_FMT);
        double fine  = calculateFine(t.getDueDate(), today);

        String updTxn  = "UPDATE transactions SET return_date=?,fine_amount=?,status='RETURNED' WHERE id=?";
        String updBook = "UPDATE books SET available_copies = available_copies + 1 WHERE id=?";

        try {
            conn.setAutoCommit(false);

            try (PreparedStatement p1 = conn.prepareStatement(updTxn)) {
                p1.setString(1, today);
                p1.setDouble(2, fine);
                p1.setInt(3, transactionId);
                p1.executeUpdate();
            }

            try (PreparedStatement p2 = conn.prepareStatement(updBook)) {
                p2.setInt(1, t.getBookId());
                p2.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ignored) {}
            e.printStackTrace();
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    // --------------------------------------------------------- FINE CALCULATION

    public double calculateFine(String dueDate, String returnDate) {
        try {
            LocalDate due  = LocalDate.parse(dueDate,  DATE_FMT);
            LocalDate ret  = LocalDate.parse(returnDate, DATE_FMT);
            long daysLate  = ChronoUnit.DAYS.between(due, ret);
            return daysLate > 0 ? daysLate * FINE_PER_DAY : 0.0;
        } catch (Exception e) {
            return 0.0;
        }
    }

    // ----------------------------------------------------------------- QUERIES

    public List<Transaction> getAllTransactions() {
        return list(JOIN_SQL + "ORDER BY t.id DESC", (PreparedStatement) null);
    }

    public List<Transaction> getIssuedTransactions() {
        String sql = JOIN_SQL + "WHERE t.status='ISSUED' ORDER BY t.due_date";
        return list(sql, (PreparedStatement) null);
    }

    public List<Transaction> getReturnedTransactions() {
        String sql = JOIN_SQL + "WHERE t.status='RETURNED' ORDER BY t.id DESC";
        return list(sql, (PreparedStatement) null);
    }

    public List<Transaction> getOverdueTransactions() {
        String sql = JOIN_SQL +
            "WHERE t.status='ISSUED' AND t.due_date < ? ORDER BY t.due_date";
        List<Transaction> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, LocalDate.now().format(DATE_FMT));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(map(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public Transaction getById(int id) {
        String sql = JOIN_SQL + "WHERE t.id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // -------------------------------------------------------------- STATISTICS

    public int getActiveIssueCount() {
        return count("SELECT COUNT(*) FROM transactions WHERE status='ISSUED'");
    }

    public int getOverdueCount() {
        String today = LocalDate.now().format(DATE_FMT);
        String sql   = "SELECT COUNT(*) FROM transactions WHERE status='ISSUED' AND due_date < '" + today + "'";
        return count(sql);
    }

    // ----------------------------------------------------------- PRIVATE UTIL

    private List<Transaction> list(String sql, PreparedStatement ignored) {
        List<Transaction> result = new ArrayList<>();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) result.add(map(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    private int count(String sql) {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Transaction map(ResultSet rs) throws SQLException {
        return new Transaction(
            rs.getInt(1),
            rs.getInt(2),
            rs.getInt(3),
            rs.getString(4),
            rs.getString(5),
            rs.getString(6),
            rs.getString(7),
            rs.getString(8),
            rs.getDouble(9),
            rs.getString(10)
        );
    }
}
