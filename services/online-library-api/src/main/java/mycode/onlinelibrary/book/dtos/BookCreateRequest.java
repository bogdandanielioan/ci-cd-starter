package mycode.onlinelibrary.book.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookCreateRequest(

        @NotBlank
        @Size(min = 1, max = 200)
        String title,

        @NotBlank
        @Size(min = 3, max = 100)
        String author,

        @NotBlank
        @Size(min = 10, max = 20)
        String isbn,

        @Min(1000)
        @Max(2100)
        Integer publishedYear,

        @NotNull
        @Min(1)
        Integer totalCopies
){}
