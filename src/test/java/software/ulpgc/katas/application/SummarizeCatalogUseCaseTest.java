package software.ulpgc.katas.application;

import org.junit.jupiter.api.Test;
import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.domain.CatalogSummary;
import software.ulpgc.katas.application.ports.BookRepository;
import software.ulpgc.katas.application.usecases.SummarizeCatalogUseCase;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SummarizeCatalogUseCaseTest {
    private static final List<Book> BOOKS = List.of(
            Book.of(1, "Old", "A", 1900, 100),
            Book.of(2, "Recent", "B", 2000, 300),
            Book.of(3, "Newest", "C", 2020, 500));

    private final BookRepository inMemory = new BookRepository() {
        @Override
        public List<Book> findAll() {
            return BOOKS;
        }

        @Override
        public List<Book> findPublishedSince(int year) {
            return BOOKS.stream().filter(book -> book.year() >= year).toList();
        }
    };

    @Test
    void summarizes_the_books_published_since_a_year() {
        CatalogSummary summary = SummarizeCatalogUseCase.of(inMemory).execute(1950);

        assertEquals(3, summary.totalBooks());
        assertEquals(List.of(BOOKS.get(1), BOOKS.get(2)), summary.books());
        assertEquals(400.0, summary.averagePages());
    }

    @Test
    void an_empty_selection_has_zero_average() {
        CatalogSummary summary = SummarizeCatalogUseCase.of(inMemory).execute(2100);

        assertEquals(0, summary.books().size());
        assertEquals(0.0, summary.averagePages());
    }
}
