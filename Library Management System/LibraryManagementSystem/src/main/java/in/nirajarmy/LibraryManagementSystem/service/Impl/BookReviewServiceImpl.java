package in.nirajarmy.LibraryManagementSystem.service.Impl;

import in.nirajarmy.LibraryManagementSystem.domain.BookLoanStatus;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.mapper.BookReviewMapper;
import in.nirajarmy.LibraryManagementSystem.model.Book;
import in.nirajarmy.LibraryManagementSystem.model.BookLoan;
import in.nirajarmy.LibraryManagementSystem.model.BookReview;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookReviewDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.CreateReviewRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.UpdateReviewRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.repository.BookLoanRepository;
import in.nirajarmy.LibraryManagementSystem.repository.BookRepository;
import in.nirajarmy.LibraryManagementSystem.repository.BookReviewRepository;
import in.nirajarmy.LibraryManagementSystem.service.BookReviewService;
import in.nirajarmy.LibraryManagementSystem.service.BookService;
import in.nirajarmy.LibraryManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class BookReviewServiceImpl implements BookReviewService {

    private final UserService userService;

    private final BookRepository bookRepository;

    private final BookReviewRepository bookReviewRepository;

    private final BookReviewMapper bookReviewMapper;

    private final BookLoanRepository bookLoanRepository;

    @Override
    public BookReviewDTO createReview(CreateReviewRequest request)
            throws UserException, Exception {

//        1. fetch the logged user
        User user = userService.getCurrentUser();

//        2. validate book exists
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(
                        () -> new Exception("Book not found!")
                );

//        3. check if user has already reviewed the book
        if (bookReviewRepository.existsByUserIdAndBookId(user.getId(), book.getId())) {

            throw new Exception("you have already reviewed this book!");
        }

//        4. check if user has read  the book
        boolean hasReadBook = hasUserReadBook(user.getId(), book.getId());

        if (!hasReadBook) {

            throw new Exception("You have not read this book");
        }

//      5. create review
        BookReview bookReview = new BookReview();
        bookReview.setUser(user);
        bookReview.setBook(book);
        bookReview.setRating(request.getRating());
        bookReview.setReviewText(request.getReviewText());
        bookReview.setTitle(request.getTitle());

        BookReview savedBookReview = bookReviewRepository.save(bookReview);

        return bookReviewMapper.toDTO(savedBookReview);
    }


    @Override
    public BookReviewDTO updateReview(Long reviewId, UpdateReviewRequest request)
            throws UserException, Exception {

//        1. fetch logged user
        User user = userService.getCurrentUser();

//        2. find the review
        BookReview bookReview = bookReviewRepository.findById(reviewId)
                .orElseThrow(
                        () -> new Exception("review not found!")
                );

//        3. check if logged user is the owner of the review
        if (!bookReview.getUser().getId().equals(user.getId())) {

            throw new Exception("you have not reviewed this book!");
        }

//        4. update review
        bookReview.setReviewText(request.getReviewText());
        bookReview.setRating(request.getRating());
        bookReview.setTitle(request.getTitle());

        BookReview savedBookReview = bookReviewRepository.save(bookReview);

        return bookReviewMapper.toDTO(savedBookReview);
    }

    @Override
    public void deleteReview(Long reviewId) throws UserException, Exception {

        User user = userService.getCurrentUser();

//        1. find the review
        BookReview bookReview = bookReviewRepository.findById(reviewId)
                .orElseThrow(
                        () -> new Exception("Review not found with id: " + reviewId)
                );

//        2. check if current user is owner of the review
        if (!bookReview.getUser().getId().equals(user.getId())) {

            throw new Exception("You can only delete your own review");
        }

        bookReviewRepository.delete(bookReview);

    }

    @Override
    public PageResponse<BookReviewDTO> getReviewsByBookId
            (Long bookId, int page, int size) throws Exception {

        Pageable pageable
                = PageRequest.of
                (page, size, Sort.by("createdAt").descending());

        Book book = bookRepository.findById(bookId)
                .orElseThrow(
                        () -> new Exception("book not found by id!")
                );

        Page<BookReview> bookReviewPage
                = bookReviewRepository.findByBook(book, pageable);

        return convertToPageResponse(bookReviewPage);
    }

    private boolean hasUserReadBook(Long userId, Long bookId) {

        List<BookLoan> bookLoans = bookLoanRepository.findByBookId(bookId);

        return bookLoans.stream()
                .anyMatch(loan ->
                        loan.getUser().getId().equals(userId)
                        && loan.getStatus() == BookLoanStatus.RETURNED
                );
    }

    private PageResponse<BookReviewDTO> convertToPageResponse
            (Page<BookReview> bookReviewPage) {

        List<BookReviewDTO> bookReviewsDTO = bookReviewPage.getContent()
                .stream()
                .map(bookReviewMapper :: toDTO)
                .collect(Collectors.toList());

        return new PageResponse<>(
                bookReviewsDTO,
                bookReviewPage.getNumber(),
                bookReviewPage.getSize(),
                bookReviewPage.getTotalElements(),
                bookReviewPage.getTotalPages(),
                bookReviewPage.isLast(),
                bookReviewPage.isFirst(),
                bookReviewPage.isEmpty()
        );
    }
}
