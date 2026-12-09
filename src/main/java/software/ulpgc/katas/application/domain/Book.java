package software.ulpgc.katas.application.domain;

public record Book(int id, String title, String author, int year, int pages) {
    public static Book of(int id, String title, String author, int year, int pages) {
        return new Book(id, title, author, year, pages);
    }
}
