package software.ulpgc.katas.application.domain;

import java.util.List;

public record CatalogSummary(int sinceYear, int totalBooks, List<Book> books) {
    public CatalogSummary {
        books = List.copyOf(books);
    }

    public static CatalogSummary of(int sinceYear, int totalBooks, List<Book> books) {
        return new CatalogSummary(sinceYear, totalBooks, books);
    }

    public double averagePages() {
        return books.stream().mapToInt(Book::pages).average().orElse(0);
    }
}
