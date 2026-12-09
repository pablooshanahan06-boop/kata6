package software.ulpgc.katas.infrastructure.sqlite;

import org.sqlite.SQLiteConfig;
import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.ports.BookRepository;
import software.ulpgc.katas.application.ports.BookRepositoryException;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class SqliteBookRepository implements BookRepository {
    private static final String SELECT_ALL = "SELECT id, title, author, year, pages FROM books ORDER BY year DESC, id";
    private static final String SELECT_SINCE = "SELECT id, title, author, year, pages FROM books WHERE year >= ? ORDER BY year DESC, id";

    private final Path database;

    private SqliteBookRepository(Path database) {
        this.database = database;
    }

    public static SqliteBookRepository of(Path database) {
        return new SqliteBookRepository(database);
    }

    @Override
    public List<Book> findAll() {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL)) {
            return booksFrom(statement);
        } catch (SQLException e) {
            throw failure(e);
        }
    }

    @Override
    public List<Book> findPublishedSince(int year) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_SINCE)) {
            statement.setInt(1, year);
            return booksFrom(statement);
        } catch (SQLException e) {
            throw failure(e);
        }
    }

    private Connection connect() throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.setReadOnly(true);
        return config.createConnection("jdbc:sqlite:" + database);
    }

    private static List<Book> booksFrom(PreparedStatement statement) throws SQLException {
        try (ResultSet rows = statement.executeQuery()) {
            List<Book> books = new ArrayList<>();
            while (rows.next()) books.add(bookFrom(rows));
            return List.copyOf(books);
        }
    }

    private static Book bookFrom(ResultSet row) throws SQLException {
        return Book.of(
                row.getInt("id"),
                row.getString("title"),
                row.getString("author"),
                row.getInt("year"),
                row.getInt("pages"));
    }

    private BookRepositoryException failure(SQLException e) {
        return new BookRepositoryException("Cannot read books from SQLite database " + database + ": " + e.getMessage(), e);
    }
}
