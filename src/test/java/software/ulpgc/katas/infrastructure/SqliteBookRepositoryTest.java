package software.ulpgc.katas.infrastructure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.ports.BookRepositoryException;
import software.ulpgc.katas.infrastructure.sqlite.SqliteBookRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqliteBookRepositoryTest {
    private static final Path DATABASE = Path.of("db", "library.db");

    @Test
    void maps_every_column_of_a_row_into_a_book() {
        Book book = SqliteBookRepository.of(DATABASE).findAll().stream()
                .filter(candidate -> candidate.id() == 5)
                .findFirst()
                .orElseThrow();

        assertEquals(Book.of(5, "Cien años de soledad", "Gabriel García Márquez", 1967, 471), book);
    }

    @Test
    void filters_by_year_with_a_parameterized_query() {
        List<Book> books = SqliteBookRepository.of(DATABASE).findPublishedSince(1980);

        assertFalse(books.isEmpty());
        assertTrue(books.stream().allMatch(book -> book.year() >= 1980));
    }

    @Test
    void reports_a_missing_database_instead_of_returning_an_empty_list(@TempDir Path folder) {
        Path missing = folder.resolve("missing.db");

        BookRepositoryException error = assertThrows(BookRepositoryException.class,
                () -> SqliteBookRepository.of(missing).findAll());

        assertTrue(error.getMessage().contains("missing.db"));
        assertFalse(Files.exists(missing));
    }
}
