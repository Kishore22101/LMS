# Library Management System (LMS)

A complete Java-based Library Management System with both:
- Desktop application (Swing + JDBC + SQLite)
- Web application (Spring Boot + JDBC + SQLite)

## Features

- Book inventory management (add, update, delete, search)
- Member management (add, update, delete, search)
- Issue and return workflow
- Automatic late fee calculation (`Rs. 2/day` after due date)
- Dashboard metrics (books, members, active loans, overdue)
- Transaction history with filters

## Tech Stack

- Java 21
- Swing (desktop UI)
- Spring Boot 3 (web UI + REST API)
- JDBC
- SQLite

## Run Desktop App

1. Run `setup.bat`
2. Run `run.bat`

## Run Web App (localhost)

1. Open `webapp/`
2. Run `run-web.bat`
3. Open `http://localhost:8080`

## Project Structure

- `src/` : Desktop LMS source
- `webapp/` : Spring Boot web LMS source
- `setup.bat`, `run.bat` : Desktop build/run scripts
- `webapp/run-web.bat` : Web launcher script
