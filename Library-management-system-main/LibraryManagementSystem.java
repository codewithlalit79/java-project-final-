import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LibraryManagementSystem extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;
    Connection conn;

    JTextField titleField, authorField, yearField, searchField, deleteField;
    JTable bookTable, issueTable;
    DefaultTableModel bookModel, issueModel;

    Color primaryColor = new Color(33, 150, 243);
    Color secondaryColor = new Color(76, 175, 80);
    Color backgroundColor = new Color(255, 255, 255);
    Color errorColor = new Color(244, 67, 54);

    static final String DB_URL = "jdbc:mysql://localhost:3306/jdbc_connection";
    static final String USER = "root";
    static final String PASS = "W7301@jqir#";

    public LibraryManagementSystem() {
        showLoginScreen();
    }

    void showLoginScreen() {
        JFrame loginFrame = new JFrame("Library Login");
        loginFrame.setSize(800, 500);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setDefaultCloseOperation(EXIT_ON_CLOSE);
        loginFrame.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new LineBorder(errorColor, 5, true));
        mainPanel.setBackground(backgroundColor);

        JLabel emojiLabel = new JLabel("\uD83D\uDCDA", JLabel.CENTER);
        emojiLabel.setFont(new Font("Serif", Font.PLAIN, 100));
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(backgroundColor);
        leftPanel.add(emojiLabel, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        formPanel.setBorder(new EmptyBorder(40, 50, 40, 50));
        formPanel.setBackground(backgroundColor);

        JLabel header = new JLabel("Welcome to Library", JLabel.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.setForeground(primaryColor);

        usernameField = new JTextField();
        usernameField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        usernameField.setBorder(BorderFactory.createTitledBorder("\uD83D\uDC64 Username"));

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        passwordField.setBorder(BorderFactory.createTitledBorder("\uD83D\uDD10 Password"));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        buttonPanel.setBackground(backgroundColor);

        JButton studentButton = createButton("Student Login", secondaryColor);
        JButton librarianButton = createButton("Librarian Login", primaryColor);

        studentButton.addActionListener(e -> {
            if (usernameField.getText().equals("student") && new String(passwordField.getPassword()).equals("password123")) {
                loginFrame.dispose();
                connect();
                showStudentUI();
            } else {
                showError(loginFrame, "\u274C Invalid credentials");
            }
        });

        librarianButton.addActionListener(e -> {
            if (usernameField.getText().equals("TAJINDER") && new String(passwordField.getPassword()).equals("ADMIN123")) {
                loginFrame.dispose();
                connect();
                showLibrarianUI();
            } else {
                showError(loginFrame, "\u274C Invalid credentials");
            }
        });

        buttonPanel.add(studentButton);
        buttonPanel.add(librarianButton);

        formPanel.add(header);
        formPanel.add(usernameField);
        formPanel.add(passwordField);
        formPanel.add(new JLabel());
        formPanel.add(buttonPanel);

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        loginFrame.add(mainPanel);
        loginFrame.setVisible(true);
    }

    void connect() {
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
        } catch (SQLException ex) {
            showError(this, "Database connection failed.");
            System.exit(1);
        }
    }

    void showStudentUI() {
        setTitle("\uD83D\uDCDA Library Management System (Student)");
        setSize(850, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(backgroundColor);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(backgroundColor);

        bookModel = new DefaultTableModel(new String[]{"ID", "Title", "Author", "Year"}, 0);
        bookTable = new JTable(bookModel);
        JScrollPane bookTableScroll = new JScrollPane(bookTable);
        bookTableScroll.setBorder(BorderFactory.createTitledBorder("\uD83D\uDCD6 Book List"));

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlPanel.setBackground(backgroundColor);
        controlPanel.setBorder(BorderFactory.createTitledBorder("\uD83D\uDD0D Search"));

        searchField = createTextField(10);
        JButton searchButton = createButton("Search", primaryColor);
        JButton refreshButton = createButton("\uD83D\uDD04 Refresh", Color.DARK_GRAY);

        searchButton.addActionListener(e -> searchBooks());
        refreshButton.addActionListener(e -> loadBooks());

        controlPanel.add(new JLabel("Search Title:"));
        controlPanel.add(searchField);
        controlPanel.add(searchButton);
        controlPanel.add(refreshButton);

        mainPanel.add(bookTableScroll, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);

        loadBooks();
    }

    void showLibrarianUI() {
        setTitle("\uD83D\uDCDA Library Management System (Librarian)");
        setSize(850, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(backgroundColor);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(backgroundColor);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBackground(backgroundColor);
        formPanel.setBorder(BorderFactory.createTitledBorder("\u2795 Add New Book"));

        titleField = createTextField();
        authorField = createTextField();
        yearField = createTextField();
        JButton addButton = createButton("Add Book", secondaryColor);
        addButton.addActionListener(e -> addBook());

        formPanel.add(new JLabel("Title:")); formPanel.add(titleField);
        formPanel.add(new JLabel("Author:")); formPanel.add(authorField);
        formPanel.add(new JLabel("Year:")); formPanel.add(yearField);
        formPanel.add(new JLabel()); formPanel.add(addButton);

        bookModel = new DefaultTableModel(new String[]{"ID", "Title", "Author", "Year"}, 0);
        bookTable = new JTable(bookModel);
        JScrollPane bookTableScroll = new JScrollPane(bookTable);
        bookTableScroll.setBorder(BorderFactory.createTitledBorder("\uD83D\uDCD6 Book List"));

        // Issue Book Table
        issueModel = new DefaultTableModel(new String[]{"ID", "Student Name", "Issue Date", "Book Title"}, 0);

        issueTable = new JTable(issueModel);
        JScrollPane issueTableScroll = new JScrollPane(issueTable);
        issueTableScroll.setBorder(BorderFactory.createTitledBorder("\uD83D\uDCE6 Issued Books"));

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlPanel.setBackground(backgroundColor);
        controlPanel.setBorder(BorderFactory.createTitledBorder("\uD83D\uDD0D Search & \u274C Delete"));

        searchField = createTextField(10);
        deleteField = createTextField(5);
        JButton searchButton = createButton("Search", primaryColor);
        JButton deleteButton = createButton("Delete by ID", errorColor);
        JButton refreshButton = createButton("\uD83D\uDD04 Refresh", Color.DARK_GRAY);

        searchButton.addActionListener(e -> searchBooks());
        deleteButton.addActionListener(e -> deleteBook());
        refreshButton.addActionListener(e -> loadBooks());

        controlPanel.add(new JLabel("Search Title:"));
        controlPanel.add(searchField);
        controlPanel.add(searchButton);
        controlPanel.add(new JLabel("Delete ID:"));
        controlPanel.add(deleteField);
        controlPanel.add(deleteButton);
        controlPanel.add(refreshButton);

        // Issue book UI
        JPanel issuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        issuePanel.setBackground(backgroundColor);
        issuePanel.setBorder(BorderFactory.createTitledBorder("\uD83D\uDCE6 Issue Book"));

        JTextField issueIdField = createTextField(5);
        JTextField studentNameField = createTextField(10);
        JButton issueButton = createButton("\uD83D\uDCE5 Issue", secondaryColor);

        issueButton.addActionListener(e -> issueBook(issueIdField.getText().trim(), studentNameField.getText().trim()));

        issuePanel.add(new JLabel("Book ID:"));
        issuePanel.add(issueIdField);
        issuePanel.add(new JLabel("Student Name:"));
        issuePanel.add(studentNameField);
        issuePanel.add(issueButton);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        bottomPanel.setBackground(backgroundColor);
        bottomPanel.add(controlPanel);
        bottomPanel.add(issuePanel);

        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(bookTableScroll, BorderLayout.CENTER);
        mainPanel.add(issueTableScroll, BorderLayout.SOUTH);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);

        loadBooks();
    }

    // Inside the showLibrarianUI() method, make sure you load the issued books correctly
    void loadBooks() {
        try {
            bookModel.setRowCount(0);
            issueModel.setRowCount(0); // Clear the issue table before reloading data

            Statement stmt = conn.createStatement();

            // Load books data
            ResultSet rsBooks = stmt.executeQuery("SELECT * FROM books");
            while (rsBooks.next()) {
                bookModel.addRow(new Object[]{
                        rsBooks.getInt("id"),
                        rsBooks.getString("title"),
                        rsBooks.getString("author"),
                        rsBooks.getInt("year")
                });
            }

            // Load issued books data
            ResultSet rsIssued = stmt.executeQuery("SELECT ib.id, b.title, ib.student_name, ib.issue_date FROM issued_books ib JOIN books b ON ib.book_id = b.id");
            while (rsIssued.next()) {
                issueModel.addRow(new Object[]{
                        rsIssued.getInt("id"),
                        rsIssued.getString("student_name"),
                        rsIssued.getDate("issue_date"),
                        rsIssued.getString("title")  // Add book title to the issued books table for reference
                });
            }

        } catch (SQLException e) {
            showError(this, "Failed to load books.");
        }
    }


    void addBook() {
        try {
            if (titleField.getText().isEmpty() || authorField.getText().isEmpty() || yearField.getText().isEmpty()) {
                showError(this, "Please fill in all fields.");
                return;
            }
            String sql = "INSERT INTO books (title, author, year) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, titleField.getText());
            stmt.setString(2, authorField.getText());
            stmt.setInt(3, Integer.parseInt(yearField.getText()));
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "\u2705 Book added!");
            titleField.setText(""); authorField.setText(""); yearField.setText("");
            loadBooks();
        } catch (Exception e) {
            showError(this, "\u26A0\uFE0F Failed to add book.");
        }
    }

    void deleteBook() {
        try {
            int id = Integer.parseInt(deleteField.getText());
            String sql = "DELETE FROM books WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            int result = stmt.executeUpdate();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "\u2705 Book deleted.");
                loadBooks();
            } else {
                showError(this, "\u26A0\uFE0F No book found with that ID.");
            }
        } catch (Exception e) {
            showError(this, "\u26A0\uFE0F Invalid ID.");
        }
    }

    void searchBooks() {
        try {
            bookModel.setRowCount(0);
            String sql = "SELECT * FROM books WHERE title LIKE ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + searchField.getText() + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                bookModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("year")
                });
            }
        } catch (Exception e) {
            showError(this, "Search failed.");
        }
    }

    void issueBook(String bookId, String studentName) {
        try {
            if (bookId.isEmpty() || studentName.isEmpty()) {
                showError(this, "\u26A0\uFE0F Please fill in all issue fields.");
                return;
            }
            String sql = "INSERT INTO issued_books (book_id, student_name, issue_date) VALUES (?, ?, NOW())";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(bookId));
            stmt.setString(2, studentName);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "\u2705 Book issued to " + studentName);
            loadBooks();
        } catch (Exception e) {
            showError(this, "\u26A0\uFE0F BOOK NOT FOUND.");
        }
    }

    void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    JTextField createTextField() {
        return createTextField(15);
    }

    JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tf.setBorder(new LineBorder(Color.GRAY, 1, true));
        return tf;
    }

    JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBorder(new EmptyBorder(5, 15, 5, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryManagementSystem());
    }
}
