import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Lab6 {

    private static final String URL  = "jdbc:h2:mem:lab6;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASS = "";

    public static void main(String[] args) throws Exception {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            conn.setAutoCommit(true);

            runScript(conn, "music-create.sql");

            task1(conn);
            task2(conn);
            task3(conn);
            task4(conn, "books.json");
            task5(conn);
            task6(conn);
            task7(conn);
            task8(conn);
        }
    }

    private static void runScript(Connection conn, String path) throws IOException, SQLException {
        String sql = Files.readString(Path.of(path));
        // Убираем комментарии -- ...
        sql = sql.replaceAll("(?m)--.*$", "");
        for (String stmt : sql.split(";")) {
            String s = stmt.trim();
            if (s.isEmpty()) continue;
            try (Statement st = conn.createStatement()) {
                st.execute(s);
            }
        }
    }

    private static void task1(Connection conn) throws SQLException {
        System.out.println("\n=== № 1. Все композиции ===");
        String sql = "SELECT id, name FROM study.music ORDER BY id";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%d | %s%n", rs.getInt("id"), rs.getString("name"));
            }
        }
    }

    private static void task2(Connection conn) throws SQLException {
        System.out.println("\n=== № 2. Композиции без букв m и t ===");
        // REGEXP_LIKE в H2: используем LOWER + LIKE
        String sql = "SELECT id, name FROM study.music " +
                     "WHERE LOWER(name) NOT LIKE '%m%' " +
                     "  AND LOWER(name) NOT LIKE '%t%'";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%d | %s%n", rs.getInt("id"), rs.getString("name"));
            }
        }
    }

    private static void task3(Connection conn) throws SQLException {
        System.out.println("\n=== № 3. Добавление композиции ===");
        String sql = "INSERT INTO study.music (name) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "Wind of Change");
            int rows = ps.executeUpdate();
            System.out.println("Добавлено строк: " + rows);
        }

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name FROM study.music ORDER BY id")) {
            while (rs.next()) {
                System.out.printf("%d | %s%n", rs.getInt("id"), rs.getString("name"));
            }
        }
    }

    private static void task4(Connection conn, String jsonPath) throws IOException, SQLException {
        System.out.println("\n=== № 4. Загрузка данных из JSON ===");

        try (Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS study.visitor (
                    id   INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(255) NOT NULL UNIQUE
                )
                """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS study.book (
                    id     INT AUTO_INCREMENT PRIMARY KEY,
                    title  VARCHAR(255) NOT NULL,
                    author VARCHAR(255),
                    year   INT,
                    CONSTRAINT uq_book UNIQUE (title, author)
                )
                """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS study.visitor_book (
                    visitor_id INT NOT NULL,
                    book_id    INT NOT NULL,
                    PRIMARY KEY (visitor_id, book_id),
                    FOREIGN KEY (visitor_id) REFERENCES study.visitor(id),
                    FOREIGN KEY (book_id)    REFERENCES study.book(id)
                )
                """);
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(jsonPath));
        if (!root.isArray()) {
            System.out.println("Ожидался JSON-массив верхнего уровня. Получено: " + root.getNodeType());
            return;
        }

        Set<String> insertedVisitors = new HashSet<>();
        Set<String> insertedBooks    = new HashSet<>();

        for (JsonNode visitorNode : root) {
            // Адаптируйте имена полей под реальный books.json!
            String visitorName = visitorNode.path("visitor").asText(
                    visitorNode.path("name").asText(null));
            if (visitorName == null || visitorName.isBlank()) continue;

            int visitorId = getOrCreateVisitor(conn, visitorName, insertedVisitors);

            JsonNode booksNode = visitorNode.path("books");
            if (booksNode.isArray()) {
                for (JsonNode b : booksNode) {
                    String title = null, author = null;
                    Integer year = null;

                    if (b.isTextual()) {
                        title = b.asText();
                    } else {
                        title  = b.path("title").asText(b.path("name").asText(null));
                        author = b.path("author").asText(null);
                        if (b.has("year") && !b.get("year").isNull())
                            year = b.get("year").asInt();
                    }
                    if (title == null || title.isBlank()) continue;

                    int bookId = getOrCreateBook(conn, title, author, year, insertedBooks);

                    String linkSql = "INSERT INTO study.visitor_book (visitor_id, book_id) " +
                                     "SELECT ?, ? WHERE NOT EXISTS (" +
                                     "  SELECT 1 FROM study.visitor_book WHERE visitor_id=? AND book_id=?)";
                    try (PreparedStatement ps = conn.prepareStatement(linkSql)) {
                        ps.setInt(1, visitorId);
                        ps.setInt(2, bookId);
                        ps.setInt(3, visitorId);
                        ps.setInt(4, bookId);
                        ps.executeUpdate();
                    }
                }
            }
        }

        System.out.println("Посетителей добавлено: " + insertedVisitors.size());
        System.out.println("Книг добавлено:        " + insertedBooks.size());

        System.out.println("\n-- Посетители --");
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name FROM study.visitor ORDER BY id")) {
            while (rs.next())
                System.out.printf("%d | %s%n", rs.getInt("id"), rs.getString("name"));
        }
        System.out.println("\n-- Книги --");
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, title, author, year FROM study.book ORDER BY id")) {
            while (rs.next())
                System.out.printf("%d | %s | %s | %s%n",
                        rs.getInt("id"), rs.getString("title"),
                        rs.getString("author"), rs.getObject("year"));
        }
    }

    private static int getOrCreateVisitor(Connection conn, String name, Set<String> cache)
            throws SQLException {
        try (PreparedStatement sel = conn.prepareStatement(
                "SELECT id FROM study.visitor WHERE name = ?")) {
            sel.setString(1, name);
            try (ResultSet rs = sel.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO study.visitor (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ins.setString(1, name);
            ins.executeUpdate();
            cache.add(name);
            try (ResultSet keys = ins.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static int getOrCreateBook(Connection conn, String title, String author,
                                       Integer year, Set<String> cache) throws SQLException {
        String key = title + "|" + (author == null ? "" : author);
        try (PreparedStatement sel = conn.prepareStatement(
                "SELECT id FROM study.book WHERE title = ? AND " +
                "(author = ? OR (author IS NULL AND ? IS NULL))")) {
            sel.setString(1, title);
            sel.setString(2, author);
            sel.setString(3, author);
            try (ResultSet rs = sel.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO study.book (title, author, year) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ins.setString(1, title);
            ins.setString(2, author);
            if (year == null) ins.setNull(3, Types.INTEGER);
            else              ins.setInt(3, year);
            ins.executeUpdate();
            cache.add(key);
            try (ResultSet keys = ins.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static void task5(Connection conn) throws SQLException {
        System.out.println("\n=== № 5. Книги, отсортированные по году ===");
        String sql = "SELECT title, author, year FROM study.book ORDER BY year";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%s | %s | %s%n",
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getObject("year"));
            }
        }
    }

    private static void task6(Connection conn) throws SQLException {
        System.out.println("\n=== № 6. Книги до 2000 года ===");
        String sql = "SELECT title, author, year FROM study.book WHERE year < 2000 ORDER BY year";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%s | %s | %s%n",
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getObject("year"));
            }
        }
    }

    private static void task7(Connection conn) throws SQLException {
        System.out.println("Добавление себя и своих книг");

        int myId = getOrCreateVisitor(conn, "Студентов Студент", new HashSet<>());

        String[][] myBooks = {
                {"Лев Толстой", "Война и Мир", "1869"},
                {"451 градус по фаренгейту", "Рей Бредбери", "1967"},
        };
        for (String[] b : myBooks) {
            int bookId = getOrCreateBook(conn, b[0], b[1],
                    Integer.parseInt(b[2]), new HashSet<>());
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO study.visitor_book (visitor_id, book_id) " +
                    "SELECT ?, ? WHERE NOT EXISTS (" +
                    "  SELECT 1 FROM study.visitor_book WHERE visitor_id=? AND book_id=?)")) {
                ps.setInt(1, myId);
                ps.setInt(2, bookId);
                ps.setInt(3, myId);
                ps.setInt(4, bookId);
                ps.executeUpdate();
            }
        }

        System.out.println("Мои книги");
        String sql = """
            SELECT b.title, b.author, b.year
            FROM study.visitor v
            JOIN study.visitor_book vb ON vb.visitor_id = v.id
            JOIN study.book b          ON b.id = vb.book_id
            WHERE v.name = ?
            ORDER BY b.year
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "Студентов Студент");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.printf("%s | %s | %s%n",
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getObject("year"));
                }
            }
        }
    }

    private static void task8(Connection conn) throws SQLException {
        System.out.println("Удаление таблиц");
        try (Statement st = conn.createStatement()) {
            st.execute("DROP TABLE IF EXISTS study.visitor_book");
            st.execute("DROP TABLE IF EXISTS study.book");
            st.execute("DROP TABLE IF EXISTS study.visitor");
        }
        System.out.println("Таблицы visitor_book, book, visitor удалены.");
    }
}