package mycode.onlinelibrary.book.dtos;

public record BookUpdateRequest(
        String title,
        String author,
        String isbn,
        Integer publishedYear,
        Integer totalCopies
){}
