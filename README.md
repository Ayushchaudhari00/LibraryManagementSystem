📚 Library Management System (Java + JDBC + PostgreSQL)

A complete console-based Library Management System in Java using JDBC and PostgreSQL.
Includes CRUD operations, search filters, borrow/return with transaction safety,
and well-structured DAO design. Great project for learning backend development in Java.

## 🚀 Features
```
Add new books
Search books by ID or Name
Update existing book details
Delete books
List all books
Borrow books (quantity reduces safely)
Return books (quantity increases safely)
Transaction-safe operations using:
commit()
rollback()
Uses PreparedStatement to prevent SQL injection
Clean DAO (Data Access Object) design
``` 
## 🛠️ Technologies Used
```
Java (JDK 17+)
PostgreSQL
JDBC
SQL
IntelliJ IDEA (or any Java IDE)
```
## 📂 Project Structure
```
LibraryManagement/
│
├── src/
│ ├── Book.java
│ ├── LibraryDAO.java
│ ├── DbUtil.java
│ └── Main.java
│
├── schema.sql
├── README.md
└── .gitignore
```

## 🗄️ Database Setup
```
Create your table using this SQL:

CREATE TABLE books (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    author VARCHAR(200),
    publisher VARCHAR(200),
    quantity INTEGER DEFAULT 1
); 
```
## 🔧 Fix sequence if ID jumps after deletion:
```
SELECT setval(
pg_get_serial_sequence('books','id'),
COALESCE((SELECT MAX(id) FROM books), 0),
true
);
```
## ⚙️ Configure Database Connection
````
Open DbUtil.java and update your PostgreSQL credentials:

private static final String URL = "jdbc:postgresql://localhost:5432/LibraryDb";
private static final String USER = "your_username";
private static final String PASS = "your_password";
````
## ▶️ How to Run the Project
1. Clone the repository
   `git clone <your-repo-url>`
2. Create the database table
**Run schema.sql in pgAdmin or psql.**
3. Update database credentials
Inside DbUtil.java.
4. Compile and run :- 
   javac Main.java
   java Main
