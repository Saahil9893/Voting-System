# 🗳️ VoteSecure: College Online Voting System

A robust, full-stack Java web application designed to handle secure online elections for college organizations and student councils. Built with a modern MVC architecture, **VoteSecure** features real-time results, fraud detection, and dedicated dashboards for Admins, Candidates, and Voters.

---

## ✨ Features

### 👤 For Voters
* **Secure Registration & Login:** Password hashing (SHA-256) and session management.
* **One-Vote Restriction:** Prevents double voting; users can only vote once per election.
* **Live Voting Dashboard:** Clean UI to view candidates, their party affiliations, and campaign goals.
* **Profile Management:** Users can update their personal information and passwords seamlessly.

### 🎤 For Candidates
* **Self-Registration:** Users can register specifically as candidates with their party name and campaign manifesto.
* **Candidate Dashboard:** View personal vote counts, current ranking, and voter engagement.

### 🛡️ For Administrators
* **Centralized Dashboard:** High-level metrics including total votes, voter turnout percentage, and fraud attempts.
* **User Management:** Safely delete users (cascading constraints keep vote counts accurate).
* **Candidate Management:** Add, edit, or remove candidates securely.
* **Live Election Results:** Real-time leaderboards and vote distributions.
* **Security & Audit Logs:** Tracks every login, vote cast, and suspicious activity (e.g., trying to vote twice or access unauthorized pages).

---

## 🛠️ Technology Stack

* **Backend:** Java 11+, Jakarta EE (Servlets & JSP)
* **Architecture:** MVC (Model-View-Controller) Pattern, DAO (Data Access Object) Pattern
* **Frontend:** HTML5, Vanilla CSS (Custom modern UI with glassmorphism), JavaScript
* **Database:** MySQL 8.0 (Relational constraints, CASCADE, SET NULL)
* **Build Tool:** Apache Maven
* **Server:** Apache Tomcat 10.1.x

---

## 🚀 Quick Setup Guide

### 1. Prerequisites
Ensure you have the following installed:
* **JDK 17+**
* **MySQL 8.0+**
* **Apache Maven**
* **Apache Tomcat 10.1+** *(Tomcat 9 will not work as this uses Jakarta EE)*

### 2. Database Setup
1. Open MySQL Command Line or Workbench.
2. Run the provided database script to create tables and dummy data:
   ```sql
   source database/schema.sql;
   ```

### 3. Application Configuration
Open `src/main/java/com/votingsystem/util/DBConnection.java` and update line 19 with your MySQL root password:
```java
private static final String DB_PASS = "your_mysql_password"; 
```

### 4. Build and Deploy
Open your terminal in the project root directory and run:
```bash
mvn clean package -DskipTests
```
Copy the generated `target/voting-system.war` file into your Tomcat's `webapps/` folder, then start Tomcat.

### 5. Access the Application
Go to: `http://localhost:8080/voting-system`

**Test Credentials:**
* **Admin:** `admin` / `admin123`
* **Voter:** `john_voter` / `voter123`

---

## 🔒 Security Implementations

* **Password Security:** All passwords are one-way hashed using SHA-256 before storage.
* **Session Fixation:** Protected routes ensure non-authenticated users are immediately redirected.
* **SQL Injection Prevention:** Uses PreparedStatement for all database queries.
* **Transactional Integrity:** Complex operations (like deleting users who have voted) are wrapped in atomic SQL transactions.

---

*Designed and developed as a comprehensive college project.*
