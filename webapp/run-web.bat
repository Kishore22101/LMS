@echo off
title LMS Web (Spring Boot)
cd /d %~dp0

where mvn >nul 2>&1
if errorlevel 1 (
  echo Maven not found in PATH.
  echo Install Maven and run this script again.
  pause
  exit /b 1
)

echo Starting LMS Web on http://localhost:8080 ...
mvn spring-boot:run
