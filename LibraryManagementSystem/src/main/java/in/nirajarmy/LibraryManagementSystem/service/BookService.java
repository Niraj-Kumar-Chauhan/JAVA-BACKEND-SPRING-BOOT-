package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.exception.BookException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.BookSearchRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;

import java.util.List;

public interface BookService {

    BookDTO createBook (BookDTO bookDTO) throws BookException;

    List<BookDTO> createBulkOfBooks (List<BookDTO> bookDTOS) throws BookException;

    BookDTO getBookById (Long bookId) throws BookException;

    BookDTO getBookByISBN (String isbn) throws BookException;

    BookDTO updateBook (Long bookId, BookDTO bookDTO) throws BookException;

    void softDeleteBook (Long bookId) throws BookException;

    void hardDelete (Long bookId) throws BookException;

    PageResponse<BookDTO> searchBookWithFilters (
            BookSearchRequest searchRequest
    );

    long getTotalActiveBooks();

    long getTotalAvailableBooks();

}
