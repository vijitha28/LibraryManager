# Library Manager

A simple console app built with Java, JDBC and MySQL.

## Features
- Add, list, search and delete books
- Issue and return books

## Setup
1. Create the database and table:
   CREATE DATABASE library_db;
   USE library_db;
   CREATE TABLE books (
     id INT AUTO_INCREMENT PRIMARY KEY,
     title VARCHAR(100) NOT NULL,
     author VARCHAR(100) NOT NULL,
     is_issued BOOLEAN DEFAULT FALSE
   );
2. Download MySQL Connector/J and put the .jar in the `lib` folder.
3. Set your MySQL password in `Main.java`.
4. Run `Main.java`.

## Tech
Java 21, MySQL 8, JDBC
