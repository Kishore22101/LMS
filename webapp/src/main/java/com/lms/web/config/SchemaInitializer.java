package com.lms.web.config;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class SchemaInitializer {

    private final JdbcTemplate jdbc;

    public SchemaInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void init() {
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS books (
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              title TEXT NOT NULL,
              author TEXT NOT NULL,
              isbn TEXT,
              category TEXT,
              total_copies INTEGER NOT NULL DEFAULT 1,
              available_copies INTEGER NOT NULL DEFAULT 1
            )
            """);

        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS members (
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              name TEXT NOT NULL,
              email TEXT,
              phone TEXT,
              membership_date TEXT NOT NULL,
              status TEXT NOT NULL DEFAULT 'ACTIVE'
            )
            """);

        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS transactions (
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              book_id INTEGER NOT NULL,
              member_id INTEGER NOT NULL,
              issue_date TEXT NOT NULL,
              due_date TEXT NOT NULL,
              return_date TEXT,
              fine_amount REAL NOT NULL DEFAULT 0.0,
              status TEXT NOT NULL DEFAULT 'ISSUED',
              FOREIGN KEY(book_id) REFERENCES books(id),
              FOREIGN KEY(member_id) REFERENCES members(id)
            )
            """);
    }
}
