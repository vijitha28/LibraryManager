import java.sql.*;
import java.util.Scanner;

public class Main {
    static final String URL = "jdbc:mysql://localhost:3306/library_db";
    static final String USER = "root";
    static final String PASSWORD = "YOUR_MYSQL_PASSWORD";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            while (true) {
                System.out.println("\n--- Library Manager ---");
                System.out.println("1. Add book");
                System.out.println("2. List books");
                System.out.println("3. Search books");
                System.out.println("4. Issue book");
                System.out.println("5. Return book");
                System.out.println("6. Delete book");
                System.out.println("7. Exit");
                System.out.print("Choose: ");
                String choice = sc.nextLine().trim();

                if (choice.equals("1")) {
                    addBook(con, sc);
                } else if (choice.equals("2")) {
                    listBooks(con);
                } else if (choice.equals("3")) {
                    searchBooks(con, sc);
                } else if (choice.equals("4")) {
                    changeStatus(con, sc, true);
                } else if (choice.equals("5")) {
                    changeStatus(con, sc, false);
                } else if (choice.equals("6")) {
                    deleteBook(con, sc);
                } else if (choice.equals("7")) {
                    System.out.println("Bye!");
                    break;
                } else {
                    System.out.println("Invalid choice, try again.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void addBook(Connection con, Scanner sc) throws SQLException {
        System.out.print("Title: ");
        String title = sc.nextLine();
        System.out.print("Author: ");
        String author = sc.nextLine();

        String sql = "INSERT INTO books (title, author) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.executeUpdate();
            System.out.println("Book added!");
        }
    }

    static void listBooks(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM books")) {
            printBooks(rs);
        }
    }

    static void searchBooks(Connection con, Scanner sc) throws SQLException {
        System.out.print("Search by title or author: ");
        String keyword = "%" + sc.nextLine() + "%";

        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                printBooks(rs);
            }
        }
    }

    static void changeStatus(Connection con, Scanner sc, boolean issue) throws SQLException {
        System.out.print("Enter book ID: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a number.");
            return;
        }

        // Only update if the book is currently in the opposite state
        String sql = "UPDATE books SET is_issued = ? WHERE id = ? AND is_issued = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, issue);
            ps.setInt(2, id);
            ps.setBoolean(3, !issue);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println(issue ? "Book issued!" : "Book returned!");
            } else {
                System.out.println(issue
                        ? "Can't issue: book not found or already issued."
                        : "Can't return: book not found or not issued.");
            }
        }
    }

    static void deleteBook(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter book ID to delete: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a number.");
            return;
        }

        System.out.print("Are you sure? (y/n): ");
        String confirm = sc.nextLine().trim();
        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }

        String sql = "DELETE FROM books WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Book deleted." : "No book found with that ID.");
        }
    }

    static void printBooks(ResultSet rs) throws SQLException {
        System.out.println("\nID | Title | Author | Status");
        boolean found = false;
        while (rs.next()) {
            found = true;
            String status = rs.getBoolean("is_issued") ? "Issued" : "Available";
            System.out.println(rs.getInt("id") + " | " + rs.getString("title")
                    + " | " + rs.getString("author") + " | " + status);
        }
        if (!found) {
            System.out.println("No books found.");
        }
    }
}