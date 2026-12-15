package in.nirajarmy.LibraryManagementSystem.service.Impl;

import in.nirajarmy.LibraryManagementSystem.exception.BookException;
import in.nirajarmy.LibraryManagementSystem.mapper.BookMapper;
import in.nirajarmy.LibraryManagementSystem.model.Book;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.BookSearchRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.repository.BookRepository;
import in.nirajarmy.LibraryManagementSystem.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    private final BookMapper bookMapper;

    @Override
    public BookDTO createBook(BookDTO bookDTO) throws BookException {

        if (bookRepository.existsByIsbn(bookDTO.getIsbn())) {

            throw new BookException
                    ("Book with ISBN " + bookDTO.getIsbn() + " already exists");
        }

        System.out.println("IN BOOK_SERVICE TO CREATE BOOK...");

        Book book = bookMapper.toEntity(bookDTO);

        book.isAvailableCopiesValid();

        Book savedBook = bookRepository.save(book);

        return bookMapper.toDTO(savedBook);
    }

    @Override
    public List<BookDTO> createBulkOfBooks(List<BookDTO> bookDTOS) throws BookException {

        List<BookDTO> createdBooks = new ArrayList<>();

        for (BookDTO bookDTO: bookDTOS) {

            BookDTO dto = createBook(bookDTO);

            createdBooks.add(dto);
        }

        return createdBooks;
    }

    @Override
    public BookDTO getBookById(Long bookId) throws BookException {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(
                        () -> new BookException("book not found!")
                );

        return bookMapper.toDTO(book);
    }

    @Override
    public BookDTO getBookByISBN(String isbn) throws BookException {

        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(
                        () -> new BookException("book not found with ISBN " + isbn)
                );

        return bookMapper.toDTO(book);
    }

    @Override
    public BookDTO updateBook(Long bookId, BookDTO bookDTO) throws BookException {

        Book existingBook = bookRepository.findById(bookId).orElseThrow(
                () -> new BookException("book not found!")
        );

        bookMapper.updateEntityFromDTO(bookDTO, existingBook);

        existingBook.isAvailableCopiesValid();

        Book savedBook = bookRepository.save(existingBook);

        return bookMapper.toDTO(savedBook);
    }

    @Override
    public void softDeleteBook(Long bookId) throws BookException {

        Book book = bookRepository.findById(bookId).orElseThrow(
                () -> new BookException("book not found!")
        );

        book.setActive(false);

        bookRepository.save(book);
    }

    @Override
    public void hardDelete(Long bookId) throws BookException {

        Book book = bookRepository.findById(bookId).orElseThrow(
                () -> new BookException("book not found")
        );

        bookRepository.delete(book);

    }

    @Override
    public PageResponse<BookDTO> searchBookWithFilters(BookSearchRequest searchRequest) {

        Pageable pageable = createPageable(
                searchRequest.getPage(),
                searchRequest.getSize(),
                searchRequest.getSortBy(),
                searchRequest.getSortDirection()
        );

        Page<Book> bookPage = bookRepository.searchBookWithFilters(
                searchRequest.getSearchTerm(),
                searchRequest.getGenreId(),
                searchRequest.getAvailableOnly(),
                pageable
        );

        return convertToPageResponse(bookPage);
    }

    @Override
    public long getTotalActiveBooks() {
        return bookRepository.countByActiveTrue();
    }

    @Override
    public long getTotalAvailableBooks() {
        return bookRepository.countAvailableBooks();
    }

    private Pageable createPageable
            (int page, int size, String sortBy, String sortDirection) {

        size = Math.min(size, 10);
        size = Math.max(size, 1);

        Sort sort = sortDirection.equalsIgnoreCase("ASC")
                ?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();

        return PageRequest.of(page, size, sort);
    }

    private PageResponse<BookDTO> convertToPageResponse (Page<Book> books) {

        List<BookDTO> bookDTOS = books.getContent()
                .stream()
                .map(bookMapper::toDTO)
                .collect(Collectors.toList());

        return new PageResponse<>( bookDTOS,
                books.getNumber(),
                books.getSize(),
                books.getTotalElements(),
                books.getTotalPages(),
                books.isLast(),
                books.isFirst(),
                books.isEmpty()
        );
    }
}
