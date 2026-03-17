@echo off
title Library Management System
java -cp "out;lib\*" com.lms.Main
if errorlevel 1 (
    echo. 
    echo ERROR: Could not start the application.
    echo Make sure you have run setup.bat first and Java is installed.
    pause
)
