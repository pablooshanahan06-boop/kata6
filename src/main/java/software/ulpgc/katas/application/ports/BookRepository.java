package software.ulpgc.katas.application.ports;

import software.ulpgc.katas.application.domain.Book;

import java.util.List;

public interface BookRepository {
    List<Book> findAll() throws BookRepositoryException;

    List<Book> findPublishedSince(int year) throws BookRepositoryException;
}
