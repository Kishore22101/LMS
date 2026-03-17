package com.lms.web.controller;

import com.lms.web.model.Book;
import com.lms.web.model.Member;
import com.lms.web.service.LibraryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final LibraryService service;

    public ApiController(LibraryService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        return service.dashboard();
    }

    @GetMapping("/books")
    public Object books(@RequestParam(required = false) String q) {
        return service.allBooks(q);
    }

    @GetMapping("/books/available")
    public Object availableBooks() {
        return service.availableBooks();
    }

    @PostMapping("/books")
    public ResponseEntity<?> createBook(@RequestBody Book book) {
        service.createBook(book);
        return ResponseEntity.ok(Map.of("message", "Book created"));
    }

    @PutMapping("/books/{id}")
    public ResponseEntity<?> updateBook(@PathVariable int id, @RequestBody Book book) {
        book.setId(id);
        boolean ok = service.updateBook(book);
        return ok ? ResponseEntity.ok(Map.of("message", "Book updated"))
            : ResponseEntity.badRequest().body(Map.of("error", "Book not found"));
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable int id) {
        boolean ok = service.deleteBook(id);
        return ok ? ResponseEntity.ok(Map.of("message", "Book deleted"))
            : ResponseEntity.badRequest().body(Map.of("error", "Delete failed"));
    }

    @GetMapping("/members")
    public Object members(@RequestParam(required = false) String q) {
        return service.allMembers(q);
    }

    @GetMapping("/members/active")
    public Object activeMembers() {
        return service.activeMembers();
    }

    @PostMapping("/members")
    public ResponseEntity<?> createMember(@RequestBody Member member) {
        if (member.getMembershipDate() == null || member.getMembershipDate().isBlank()) {
            member.setMembershipDate(LocalDate.now().toString());
        }
        if (member.getStatus() == null || member.getStatus().isBlank()) {
            member.setStatus("ACTIVE");
        }
        service.createMember(member);
        return ResponseEntity.ok(Map.of("message", "Member created"));
    }

    @PutMapping("/members/{id}")
    public ResponseEntity<?> updateMember(@PathVariable int id, @RequestBody Member member) {
        member.setId(id);
        boolean ok = service.updateMember(member);
        return ok ? ResponseEntity.ok(Map.of("message", "Member updated"))
            : ResponseEntity.badRequest().body(Map.of("error", "Member not found"));
    }

    @DeleteMapping("/members/{id}")
    public ResponseEntity<?> deleteMember(@PathVariable int id) {
        boolean ok = service.deleteMember(id);
        return ok ? ResponseEntity.ok(Map.of("message", "Member deleted"))
            : ResponseEntity.badRequest().body(Map.of("error", "Delete failed"));
    }

    @GetMapping("/transactions")
    public Object transactions(@RequestParam(required = false) String status) {
        return service.allTransactions(status);
    }

    @PostMapping("/transactions/issue")
    public ResponseEntity<?> issueBook(@RequestBody Map<String, Object> request) {
        int bookId = ((Number) request.get("bookId")).intValue();
        int memberId = ((Number) request.get("memberId")).intValue();
        String dueDate = request.get("dueDate").toString();
        boolean ok = service.issueBook(bookId, memberId, dueDate);
        return ok ? ResponseEntity.ok(Map.of("message", "Book issued"))
            : ResponseEntity.badRequest().body(Map.of("error", "No available copies"));
    }

    @PostMapping("/transactions/{id}/return")
    public ResponseEntity<?> returnBook(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.returnBook(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/fine-preview")
    public Map<String, Object> finePreview(@RequestParam String dueDate) {
        double fine = service.finePreview(dueDate, LocalDate.now().toString());
        return Map.of("fine", fine);
    }
}
