package software.ulpgc.katas.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.katas.application.ports.BookRepository;
import software.ulpgc.katas.infrastructure.csv.CsvBookRepository;
import software.ulpgc.katas.infrastructure.sqlite.SqliteBookRepository;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdapterEquivalenceTest {
    private final BookRepository sqlite = SqliteBookRepository.of(Path.of("db", "library.db"));
    private final BookRepository csv = CsvBookRepository.of(Path.of("data", "books.csv"));

    @Test
    void both_adapters_return_the_same_books() {
        assertEquals(sqlite.findAll(), csv.findAll());
    }

    @Test
    void both_adapters_apply_the_same_filter() {
        for (int year : new int[]{1600, 1950, 1980, 2100}) {
            assertEquals(sqlite.findPublishedSince(year), csv.findPublishedSince(year), "since " + year);
        }
    }
}
