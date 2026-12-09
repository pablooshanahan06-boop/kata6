package software.ulpgc.katas;

import software.ulpgc.katas.application.domain.CatalogSummary;
import software.ulpgc.katas.application.ports.BookRepository;
import software.ulpgc.katas.application.ports.BookRepositoryException;
import software.ulpgc.katas.application.usecases.SummarizeCatalogUseCase;
import software.ulpgc.katas.infrastructure.console.ConsoleSummaryPrinter;
import software.ulpgc.katas.infrastructure.csv.CsvBookRepository;
import software.ulpgc.katas.infrastructure.sqlite.SqliteBookRepository;

import java.nio.file.Path;

public final class Main {
    private static final Path DATABASE = Path.of("db", "library.db");
    private static final Path CSV_FILE = Path.of("data", "books.csv");
    private static final int DEFAULT_SINCE_YEAR = 1950;

    public static void main(String[] args) {
        int exitCode = run(args);
        if (exitCode != 0) System.exit(exitCode);
    }

    private static int run(String[] args) {
        String source = args.length > 0 ? args[0] : "sqlite";
        try {
            int sinceYear = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_SINCE_YEAR;
            CatalogSummary summary = SummarizeCatalogUseCase.of(repositoryFor(source)).execute(sinceYear);
            ConsoleSummaryPrinter.of(System.out).print(source, summary);
            return 0;
        } catch (BookRepositoryException e) {
            System.err.println("[REPOSITORY ERROR] " + e.getMessage());
            return 1;
        } catch (IllegalArgumentException e) {
            System.err.println("[USAGE] " + e.getMessage() + System.lineSeparator() + "Usage: Main [sqlite|csv] [sinceYear]");
            return 2;
        }
    }

    private static BookRepository repositoryFor(String source) {
        return switch (source) {
            case "sqlite" -> SqliteBookRepository.of(DATABASE);
            case "csv" -> CsvBookRepository.of(CSV_FILE);
            default -> throw new IllegalArgumentException("Unknown source '" + source + "'");
        };
    }
}
