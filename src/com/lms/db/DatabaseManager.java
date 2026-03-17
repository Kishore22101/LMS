package com.lms.db;

import java.sql.*;

public class DatabaseManager {

    private static DatabaseManager instance;
    private Connection connection;
    private static final String DB_URL = "jdbc:sqlite:library.db";

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            Statement s = connection.createStatement();
            s.execute("PRAGMA foreign_keys = ON");
            s.close();
            createTables();
        } catch (Exception e) {
            throw new RuntimeException("Database init failed: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        stmt.execute(
            "CREATE TABLE IF NOT EXISTS books (" +
            "  id               INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  title            TEXT    NOT NULL," +
            "  author           TEXT    NOT NULL," +
            "  isbn             TEXT," +
            "  category         TEXT," +
            "  total_copies     INTEGER NOT NULL DEFAULT 1," +
            "  available_copies INTEGER NOT NULL DEFAULT 1" +
            ")"
        );

        stmt.execute(
            "CREATE TABLE IF NOT EXISTS members (" +
            "  id               INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  name             TEXT    NOT NULL," +
            "  email            TEXT," +
            "  phone            TEXT," +
            "  membership_date  TEXT    NOT NULL," +
            "  status           TEXT    NOT NULL DEFAULT 'ACTIVE'" +
            ")"
        );

        stmt.execute(
            "CREATE TABLE IF NOT EXISTS transactions (" +
            "  id          INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  book_id     INTEGER NOT NULL," +
            "  member_id   INTEGER NOT NULL," +
            "  issue_date  TEXT    NOT NULL," +
            "  due_date    TEXT    NOT NULL," +
            "  return_date TEXT," +
            "  fine_amount REAL    NOT NULL DEFAULT 0.0," +
            "  status      TEXT    NOT NULL DEFAULT 'ISSUED'," +
            "  FOREIGN KEY(book_id)   REFERENCES books(id)," +
            "  FOREIGN KEY(member_id) REFERENCES members(id)" +
            ")"
        );

        stmt.close();
    }
}
