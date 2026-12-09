package software.ulpgc.katas.infrastructure.csv;

import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.ports.BookRepository;
import software.ulpgc.katas.application.ports.BookRepositoryException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public final class CsvBookRepository implements BookRepository {
    private static final String SEPARATOR = ";";
    private static final Comparator<Book> NEWEST_FIRST = Comparator.comparingInt(Book::year).reversed().thenComparingInt(Book::id);

    private final Path file;

    private CsvBookRepository(Path file) {
        this.file = file;
    }

    public static CsvBookRepository of(Path file) {
        return new CsvBookRepository(file);
    }

    @Override
    public List<Book> findAll() {
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return lines.skip(1)
                    .filter(line -> !line.isBlank())
                    .map(this::bookFrom)
                    .sorted(NEWEST_FIRST)
                    .toList();
        } catch (IOException e) {
            String reason = e instanceof NoSuchFileException ? "file not found" : e.getMessage();
            throw new BookRepositoryException("Cannot read books from CSV file " + file + ": " + reason, e);
        }
    }

    @Override
    public List<Book> findPublishedSince(int year) {
        return findAll().stream().filter(book -> book.year() >= year).toList();
    }

    private Book bookFrom(String line) {
        String[] fields = line.split(SEPARATOR, -1);
        if (fields.length != 5) {
            throw new BookRepositoryException("Malformed CSV line in " + file + ": " + line, null);
        }
        try {
            return Book.of(
                    Integer.parseInt(fields[0].strip()),
                    fields[1].strip(),
                    fields[2].strip(),
                    Integer.parseInt(fields[3].strip()),
                    Integer.parseInt(fields[4].strip()));
        } catch (NumberFormatException e) {
            throw new BookRepositoryException("Malformed number in " + file + ": " + line, e);
        }
    }
}
