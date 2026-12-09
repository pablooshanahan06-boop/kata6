package software.ulpgc.katas.application.usecases;

import software.ulpgc.katas.application.domain.CatalogSummary;
import software.ulpgc.katas.application.ports.BookRepository;

public final class SummarizeCatalogUseCase {
    private final BookRepository repository;

    private SummarizeCatalogUseCase(BookRepository repository) {
        this.repository = repository;
    }

    public static SummarizeCatalogUseCase of(BookRepository repository) {
        return new SummarizeCatalogUseCase(repository);
    }

    public CatalogSummary execute(int sinceYear) {
        int totalBooks = repository.findAll().size();
        return CatalogSummary.of(sinceYear, totalBooks, repository.findPublishedSince(sinceYear));
    }
}
