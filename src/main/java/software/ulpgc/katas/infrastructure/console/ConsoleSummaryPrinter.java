package software.ulpgc.katas.infrastructure.console;

import software.ulpgc.katas.application.domain.Book;
import software.ulpgc.katas.application.domain.CatalogSummary;

import java.io.PrintStream;
import java.util.Locale;

public final class ConsoleSummaryPrinter {
    private final PrintStream out;

    private ConsoleSummaryPrinter(PrintStream out) {
        this.out = out;
    }

    public static ConsoleSummaryPrinter of(PrintStream out) {
        return new ConsoleSummaryPrinter(out);
    }

    public void print(String source, CatalogSummary summary) {
        out.println("Source: " + source);
        out.printf("Books published since %d: %d of %d%n", summary.sinceYear(), summary.books().size(), summary.totalBooks());
        summary.books().forEach(this::print);
        out.printf(Locale.ROOT, "Average pages: %.1f%n", summary.averagePages());
    }

    private void print(Book book) {
        out.printf("  [%d] %d  %s - %s (%d pages)%n", book.id(), book.year(), book.title(), book.author(), book.pages());
    }
}
