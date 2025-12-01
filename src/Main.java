import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final LibraryDAO dao = new LibraryDAO();

    public static void main(String[] args) {
        System.out.println("=== Library Management Console ===");

        while (true) {
            printMenu();
            int choice = readInt("Choose option: ");

            switch (choice) {
                case 1 -> addBookFlow();
                case 2 -> searchByIdFlow();
                case 3 -> searchByNameFlow();
                case 4 -> updateBookFlow();
                case 5 -> deleteBookFlow();
                case 6 -> listAllFlow();
                case 7 -> borrowBookFlow();
                case 8 -> returnBookFlow();
                case 9 -> {
                    System.out.println("Exiting. Goodbye!");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid choice — try again.");
            }

            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("1. Add book");
        System.out.println("2. Search book by ID");
        System.out.println("3. Search book by name");
        System.out.println("4. Update book");
        System.out.println("5. Delete book");
        System.out.println("6. List all books");
        System.out.println("7. Borrow book");
        System.out.println("8. Return book");
        System.out.println("9. Exit");
    }

    // ---------- Flows ----------
    private static void addBookFlow() {
        System.out.println("--- Add Book ---");
        String name = readLine("Enter name: ");
        String author = readLine("Enter author: ");
        String publisher = readLine("Enter publisher: ");
        int quantity = readInt("Enter quantity: ");
        Book book = new Book(name, author, publisher, quantity);
        boolean ok = LibraryDAO.addBook(book);
        System.out.println(ok ? "Book added successfully." : "Failed to add book.");
    }

    private static void searchByIdFlow() {
        System.out.println("--- Search by ID ---");
        int id = readInt("Enter id: ");
        Book b = dao.getBookById(id);
        if (b != null) System.out.println(b);
        else System.out.println("Book not found.");
    }

    private static void searchByNameFlow() {
        System.out.println("--- Search by Name ---");
        String name = readLine("Enter name (partial or full): ");
        Book b = dao.getBookByName(name);
        if (b != null) System.out.println(b);
        else System.out.println("Book not found.");
    }

    private static void updateBookFlow() {
        System.out.println("--- Update Book ---");
        int id = readInt("Enter id of the book to update: ");
        Book existing = dao.getBookById(id);
        if (existing == null) {
            System.out.println("Book not found.");
            return;
        }

        System.out.println("Current: " + existing);
        System.out.println("Press ENTER to keep current value.");

        String name = readLine("New name [" + existing.getName() + "]: ");
        String author = readLine("New author [" + existing.getAuthor() + "]: ");
        String publisher = readLine("New publisher [" + existing.getPublisher() + "]: ");
        String qStr = readLine("New quantity [" + existing.getQuantity() + "]: ");

        if (!name.isBlank()) existing.setName(name);
        if (!author.isBlank()) existing.setAuthor(author);
        if (!publisher.isBlank()) existing.setPublisher(publisher);
        if (!qStr.isBlank()) {
            try {
                existing.setQuantity(Integer.parseInt(qStr.trim()));
            } catch (NumberFormatException e) {
                System.out.println("Invalid quantity input — keeping old value.");
            }
        }

        boolean ok = dao.UpdateBook(existing);
        System.out.println(ok ? "Update successful." : "Update failed.");
    }

    private static void deleteBookFlow() {
        System.out.println("--- Delete Book ---");
        int id = readInt("Enter id to delete: ");
        boolean ok = dao.Delete(id);
        System.out.println(ok ? "Deleted successfully." : "Delete failed or id not found.");
    }

    private static void listAllFlow() {
        System.out.println("--- All Books ---");
        List<Book> list = dao.getAllBooks();
        if (list.isEmpty()) {
            System.out.println("No books found.");
        } else {
            list.forEach(System.out::println);
        }
    }

    private static void borrowBookFlow() {
        System.out.println("--- Borrow Book ---");
        int id = readInt("Enter book id to borrow: ");
        boolean ok = dao.borrowBook(id);
        System.out.println(ok ? "Borrowed successfully." : "Cannot borrow (not found or no copies).");
    }

    private static void returnBookFlow() {
        System.out.println("--- Return Book ---");
        int id = readInt("Enter book id to return: ");
        boolean ok = dao.returnBook(id);
        System.out.println(ok ? "Return successful." : "Return failed (book not found).");
    }


    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }
}
