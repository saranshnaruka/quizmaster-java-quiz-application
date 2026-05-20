# QuizMaster - Java-Based Quiz Application

QuizMaster is a Java-based desktop quiz application developed using Java Swing and SQLite.

## Project Overview

This application allows users to register, log in, select a subject, attempt a timed quiz, view results, and check quiz history. It demonstrates Object-Oriented Programming concepts, GUI development, database connectivity, and secure authentication.

## Features

- User registration and login
- SHA-256 password hashing
- Java Swing graphical user interface
- SQLite database integration using JDBC
- Multiple quiz subjects
- Countdown timer
- Adaptive difficulty
- Hint system
- Score calculation
- Result analysis
- Quiz history tracking

## Technologies Used

- Java
- Java Swing
- SQLite
- JDBC

## Requirements

- Java 17 or higher
- SQLite JDBC driver: `sqlite-jdbc-3.51.3.0.jar`

## How to Run

### Step 1: Setup the database

For Mac/Linux:

```bash
javac -encoding UTF-8 -cp ".:sqlite-jdbc-3.51.3.0.jar" SetupDB.java
java -cp ".:sqlite-jdbc-3.51.3.0.jar" SetupDB