package com.lms.web.service;

import com.lms.web.model.Book;
import com.lms.web.model.LoanTransaction;
import com.lms.web.model.Member;
import com.lms.web.repo.BookRepository;
import com.lms.web.repo.MemberRepository;
import com.lms.web.repo.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LibraryService {

    public static final int DEFAULT_LOAN_DAYS = 14;
    public static final double FINE_PER_DAY = 2.0;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final BookRepository books;
    private final MemberRepository members;
    private final TransactionRepository transactions;

    public LibraryService(BookRepository books, MemberRepository members, TransactionRepository transactions) {
        this.books = books;
        this.members = members;
        this.transactions = transactions;
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> data = new HashMap<>();
        String today = LocalDate.now().format(FMT);
        data.put("totalBooks", books.countAll());
        data.put("totalMembers", members.countAll());
        data.put("activeLoans", transactions.countActiveIssued());
        data.put("overdue", transactions.countOverdue(today));
        data.put("recent", transactions.findAll().stream().limit(10).toList());
        return data;
    }

    public List<Book> allBooks(String q) {
        return (q == null || q.isBlank()) ? books.findAll() : books.search(q.trim());
    }

    public List<Member> allMembers(String q) {
        return (q == null || q.isBlank()) ? members.findAll() : members.search(q.trim());
    }

    public List<LoanTransaction> allTransactions(String status) {
        if ("ISSUED".equalsIgnoreCase(status)) {
            return transactions.findIssued();
        }
        if ("RETURNED".equalsIgnoreCase(status)) {
            return transactions.findReturned();
        }
        return transactions.findAll();
    }

    public List<Book> availableBooks() {
        return books.findAvailable();
    }

    public List<Member> activeMembers() {
        return members.findActive();
    }

    public double finePreview(String dueDate, String returnDate) {
        LocalDate due = LocalDate.parse(dueDate, FMT);
        LocalDate ret = LocalDate.parse(returnDate, FMT);
        long lateDays = ChronoUnit.DAYS.between(due, ret);
        return lateDays > 0 ? lateDays * FINE_PER_DAY : 0.0;
    }

    @Transactional
    public boolean issueBook(int bookId, int memberId, String dueDate) {
        boolean reserved = transactions.decreaseAvailableBook(bookId);
        if (!reserved) {
            return false;
        }
        transactions.createIssue(bookId, memberId, LocalDate.now().format(FMT), dueDate);
        return true;
    }

    @Transactional
    public Map<String, Object> returnBook(int transactionId) {
        LoanTransaction tx = transactions.findById(transactionId);
        if (tx == null || !"ISSUED".equalsIgnoreCase(tx.getStatus())) {
            throw new IllegalArgumentException("Invalid issued transaction");
        }

        String returnDate = LocalDate.now().format(FMT);
        double fine = finePreview(tx.getDueDate(), returnDate);

        boolean updated = transactions.closeIssue(transactionId, returnDate, fine);
        if (!updated) {
            throw new IllegalStateException("Could not close transaction");
        }

        transactions.increaseAvailableBook(tx.getBookId());

        Map<String, Object> response = new HashMap<>();
        response.put("fine", fine);
        response.put("transactionId", transactionId);
        response.put("bookTitle", tx.getBookTitle());
        response.put("memberName", tx.getMemberName());
        return response;
    }

    public void createBook(Book b) { books.insert(b); }
    public boolean updateBook(Book b) { return books.update(b); }
    public boolean deleteBook(int id) { return books.delete(id); }

    public void createMember(Member m) { members.insert(m); }
    public boolean updateMember(Member m) { return members.update(m); }
    public boolean deleteMember(int id) { return members.delete(id); }
}
