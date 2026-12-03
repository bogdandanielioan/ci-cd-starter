package mycode.onlinelibrary.book.dtos;

public record BookResponse(
        int id,
        String title,
        String author,
        String isbn,
        Integer publishedYear,
        int totalCopies,
        int availableCopies
){}
