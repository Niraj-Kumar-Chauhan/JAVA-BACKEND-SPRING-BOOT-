package in.nirajarmy.LibraryManagementSystem.controller;


import in.nirajarmy.LibraryManagementSystem.exception.BookException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.BookSearchRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.ApiResponse;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> getBookById
            (@PathVariable Long id) throws BookException {

        BookDTO bookDTO = bookService.getBookById(id);

        return ResponseEntity.ok(bookDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookDTO> updateBook
            (@PathVariable Long id, @RequestBody BookDTO bookDTO)
            throws BookException {

        BookDTO responseDTO  = bookService.updateBook(id, bookDTO);

        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> softDelete
            (@PathVariable Long id) throws BookException {

        bookService.softDeleteBook(id);

        return ResponseEntity.ok
                (new ApiResponse("book deleted softly", true));
    }

    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<ApiResponse> hardDelete
            (@PathVariable Long id) throws BookException {

        bookService.hardDelete(id);

        return ResponseEntity.ok
                (new ApiResponse("book deleted permanent", true));
    }

    @GetMapping
    public ResponseEntity<PageResponse<BookDTO>> searchBooks (
            @RequestParam(required = false) Long genreId,
            @RequestParam(required = false, defaultValue = "false") Boolean availableOnly,
            @RequestParam(defaultValue = "true") boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection
    ) {

        BookSearchRequest searchRequest = new BookSearchRequest();
        searchRequest.setGenreId(genreId);
        searchRequest.setAvailableOnly(availableOnly);
        searchRequest.setSize(size);
        searchRequest.setPage(page);
        searchRequest.setSortBy(sortBy);
        searchRequest.setSortDirection(sortDirection);

        PageResponse<BookDTO> books = bookService.searchBookWithFilters(searchRequest);

        return ResponseEntity.ok(books);

    }

    @PostMapping("/search")
    public ResponseEntity<PageResponse<BookDTO>> advancedSearch
            (@RequestBody BookSearchRequest searchRequest) {

        PageResponse<BookDTO> books =
                bookService.searchBookWithFilters(searchRequest);

        return ResponseEntity.ok(books);
    }

    @GetMapping("/state")
    public ResponseEntity<BookStatesResponse> getBookStates () {

        long totalActive = bookService.getTotalActiveBooks();

        long totalAvailable = bookService.getTotalAvailableBooks();

        BookStatesResponse state =
                new BookStatesResponse(totalActive, totalAvailable);

        return ResponseEntity.ok(state);
    }

    public static class BookStatesResponse {

        public long totalActiveBooks;

        public long totalAvailableBooks;

        public BookStatesResponse (long totalActiveBooks, long totalAvailableBooks) {

            this.totalActiveBooks = totalActiveBooks;

            this.totalAvailableBooks = totalAvailableBooks;
        }
    }
}
