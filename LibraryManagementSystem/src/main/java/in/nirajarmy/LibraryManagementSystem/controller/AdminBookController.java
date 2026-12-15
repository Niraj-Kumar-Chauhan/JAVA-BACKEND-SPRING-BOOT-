package in.nirajarmy.LibraryManagementSystem.controller;


import in.nirajarmy.LibraryManagementSystem.exception.BookException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookDTO;
import in.nirajarmy.LibraryManagementSystem.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/books")
public class AdminBookController {

    private final BookService bookService;

    @PostMapping
    public ResponseEntity<BookDTO> createBook
            ( @Valid @RequestBody BookDTO bookDTO) throws BookException {

        System.out.println("IN BOOK_SERVICE TO CREATE BOOK...");

        BookDTO createdBook = bookService.createBook(bookDTO);

        return ResponseEntity.ok(createdBook);
    }

    @PostMapping("/bulk")
    public ResponseEntity<?> createBulkBook
            ( @Valid @RequestBody List<BookDTO> bookDTOS) throws BookException {

        List<BookDTO> createdBulkBook = bookService.createBulkOfBooks(bookDTOS);

        return ResponseEntity.ok(createdBulkBook);
    }
}
