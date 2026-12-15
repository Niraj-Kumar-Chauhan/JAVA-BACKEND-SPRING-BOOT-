package in.nirajarmy.LibraryManagementSystem.service.Impl;

import in.nirajarmy.LibraryManagementSystem.domain.BookLoanStatus;
import in.nirajarmy.LibraryManagementSystem.domain.BookLoanType;
import in.nirajarmy.LibraryManagementSystem.exception.BookException;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.mapper.BookLoanMapper;
import in.nirajarmy.LibraryManagementSystem.model.Book;
import in.nirajarmy.LibraryManagementSystem.model.BookLoan;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookLoanDTO;
import in.nirajarmy.LibraryManagementSystem.payload.dto.SubscriptionDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.BookLoanSearchRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.CheckinRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.CheckoutRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.RenewalRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.repository.BookLoanRepository;
import in.nirajarmy.LibraryManagementSystem.repository.BookRepository;
import in.nirajarmy.LibraryManagementSystem.service.BookLoanService;
import in.nirajarmy.LibraryManagementSystem.service.SubscriptionService;
import in.nirajarmy.LibraryManagementSystem.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class BookLoanServiceImpl implements BookLoanService {

    private final BookLoanRepository bookLoanRepository;

    private final UserService userService;

    private final BookRepository bookRepository;

    private final SubscriptionService subscriptionService;

    private final BookLoanMapper bookLoanMapper;


    @Override
    public BookLoanDTO checkoutBook(CheckoutRequest checkoutRequest)
            throws UserException, Exception {

        User user = userService.getCurrentUser();

        return checkoutBookForUser(user.getId(), checkoutRequest);
    }

    @Override
    public BookLoanDTO checkoutBookForUser
            (Long userId, CheckoutRequest checkoutRequest)
            throws Exception, UserException {

//        1. validate user exist
        User user = userService.findById(userId);

//        2. validate user has active subscription

        SubscriptionDTO subscription =
                subscriptionService.getUserActiveSubscription(user.getId());

//        3. validate book exists and is available
        Book book = bookRepository.findById(checkoutRequest.getBookId())
                .orElseThrow(
                        () -> new BookException(
                                "Book not found with id " + checkoutRequest.getBookId()
                        )
                );

        if (!book.getActive()) {

            throw new BookException("Book is not active");
        }

        if (book.getAvailableCopies() <= 0) {

            throw new BookException("Book is not available");
        }

//      4. check if user already has this book checkout
        if (bookLoanRepository.hasActiveCheckout(user.getId(), book.getId())) {

            throw new BookException("book already has active checkout");
        }

//        5. check user's active checkout limit
        long activeCheckouts
                = bookLoanRepository.countActiveBookLoansByUser(user.getId());

        int maxBooksAllowed = subscription.getMaxBooksAllowed();

        if (activeCheckouts >= maxBooksAllowed) {

            throw new Exception("you have reached your maximum number of books allowed");
        }

//        6. check for overdue books
        long overdueCounts
                = bookLoanRepository.countOverdueBookLoanByUser(user.getId());

        if (overdueCounts > 0) {

            throw new Exception("first return old overdue book!");
        }

//        7. create book loan
        BookLoan bookLoan = BookLoan.builder()
                .user(user)
                .book(book)
                .type(BookLoanType.CHECKOUT)
                .status(BookLoanStatus.CHECKED_OUT)
                .checkoutDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(checkoutRequest.getCheckoutDays()))
                .renewalCount(0)
                .notes(checkoutRequest.getNotes())
                .maxRenewals(2)
                .isOverdue(false)
                .overdueDays(0)
                .build();

//        8. update book available copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

//        9. save book loan
        BookLoan savedBookLoan = bookLoanRepository.save(bookLoan);

        return bookLoanMapper.toDTO(savedBookLoan);
    }

    @Override
    public BookLoanDTO checkInBook(CheckinRequest checkinRequest)
            throws UserException, Exception {

//        1. validate book loan exists
        BookLoan bookLoan = bookLoanRepository.findById(checkinRequest.getBookLoanId())
                .orElseThrow(
                        () -> new Exception("Book not found!")
                );

//        2. check if already returned
        if (!bookLoan.isActive()) {

            throw new BookException("book loan is not active");
        }

//        3. set return date
        bookLoan.setReturnDate(LocalDate.now());

//        4.
        BookLoanStatus condition = checkinRequest.getCondition();

        if (condition == null) {

            condition = BookLoanStatus.RETURNED;
        }

        bookLoan.setStatus(condition);

//        5. fine todo

        bookLoan.setOverdueDays(0);
        bookLoan.setIsOverdue(false);

//        6.

        bookLoan.setNotes("book returned by user");

//        7. update book availability
        if (condition != BookLoanStatus.LOST) {

            Book book = bookLoan.getBook();
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            bookRepository.save(book);

//            8. process next reservation (todo)
        }

        BookLoan savedBookLoan = bookLoanRepository.save(bookLoan);

        return bookLoanMapper.toDTO(savedBookLoan);
    }

    @Override
    public BookLoanDTO renewCheckout(RenewalRequest renewalRequest) throws Exception {

//        1. validate book loan exists
        BookLoan bookLoan = bookLoanRepository.findById(renewalRequest.getBookLoanId())
                .orElseThrow(
                        () -> new Exception("book loan not found!")
                );

//        2. check if can be renewed
        if (!bookLoan.canRenew()) {
            throw new Exception("book loan cannot be renewed");
        }

//        3. update due date
        bookLoan.setDueDate
                (bookLoan.getDueDate().plusDays(renewalRequest.getExtensionDays()));

        bookLoan.setRenewalCount(bookLoan.getRenewalCount() + 1);

        bookLoan.setNotes("book renewed by the user");

        BookLoan savedBookLoan = bookLoanRepository.save(bookLoan);

        return bookLoanMapper.toDTO(savedBookLoan);
    }

    @Override
    public PageResponse<BookLoanDTO> getMyBookLoans
            (BookLoanStatus status, int page, int size) throws UserException {

        User currentUser = userService.getCurrentUser();

        Page<BookLoan> bookLoanPage;

        if (status != null) {

            // return only active checkouts, sorted by due date
            Pageable pageable =
                    PageRequest.of(page, size, Sort.by("dueDate").ascending());

            bookLoanPage = bookLoanRepository
                    .findByStatusAndUser(status, currentUser, pageable);

        } else {

            /* return all history (both active and returned),
             sorted by creation date descending */
            Pageable pageable = PageRequest
                    .of(page, size, Sort.by("createdAt").ascending());

            bookLoanPage = bookLoanRepository.findByUserId(currentUser.getId(), pageable);
        }
        return convertToPageResponse(bookLoanPage);
    }

    @Override
    public PageResponse<BookLoanDTO> getBookLoans(BookLoanSearchRequest searchRequest) {

//        1. Build pageable with sorting, size, etc.
        Pageable pageable = createPageable(
                searchRequest.getPage(),
                searchRequest.getSize(),
                searchRequest.getSortBy(),
                searchRequest.getSortDirection()
        );

        Page<BookLoan> bookLoanPage;
//        2. Apply filtering logic dynamically
        if (Boolean.TRUE.equals(searchRequest.getOverdueOnly())) {
            // fetch overdue loan
            bookLoanPage = bookLoanRepository
                    .findOverdueBookLoans(LocalDate.now(), pageable);

        } else if (searchRequest.getUserId() != null) {
            // fetch loans by specific user
            bookLoanPage = bookLoanRepository
                    .findByUserId(searchRequest.getUserId(), pageable);

        } else if (searchRequest.getBookId() != null) {
            // fetch loans by specific book
            bookLoanPage = bookLoanRepository
                    .findByBookId(searchRequest.getBookId(), pageable);

        } else if (searchRequest.getStatus() != null) {
            // fetch loans by loans status
            bookLoanPage = bookLoanRepository
                    .findByStatus(searchRequest.getStatus(), pageable);
        } else if (
                searchRequest.getStartDate() != null
                        && searchRequest.getEndDate() != null
        ) {

            // fetch loans within date range
            bookLoanPage = bookLoanRepository
                    .findBookLoansByDateRange(
                            searchRequest.getStartDate(),
                            searchRequest.getEndDate(),
                            pageable
                    );
        } else {

            // Defaults: return all loans
            bookLoanPage = bookLoanRepository.findAll(pageable);
        }

//        3. convert entities to DTOs and wrap in response object
        return convertToPageResponse(bookLoanPage);
    }

    @Override
    public int updateOverdueBookLoan() {

        Pageable pageable = PageRequest.of(0, 1000); // process in batch

        Page<BookLoan> bookLoanPage = bookLoanRepository
                .findOverdueBookLoans(LocalDate.now(), pageable);

        int updateCount = 0;
        for (BookLoan bookLoan : bookLoanPage.getContent()) {

            if (bookLoan.getStatus() == BookLoanStatus.CHECKED_OUT) {

                bookLoan.setStatus(BookLoanStatus.OVERDUE);
                bookLoan.setIsOverdue(true);

                // calculate overdue days
                int overdueDays
                        = calculateOverdueDays(bookLoan.getDueDate(), LocalDate.now());

                bookLoan.setOverdueDays(overdueDays);

                bookLoanRepository.save(bookLoan);

                updateCount++;
            }
        }
        return updateCount;
    }

    private Pageable createPageable
            (int page, int size, String sortBy, String sortDirection) {

        size = Math.max(size, 1);

        size = Math.min(size, 100);

        Sort sort = sortDirection.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        return PageRequest.of(page, size, sort);
    }


    private PageResponse<BookLoanDTO>
    convertToPageResponse(Page<BookLoan> bookLoanPage) {

        List<BookLoanDTO> bookLoanDTOS = bookLoanPage.getContent()
                .stream()
                .map(bookLoanMapper::toDTO)
                .toList();

        return new PageResponse<>(
                bookLoanDTOS,
                bookLoanPage.getNumber(),
                bookLoanPage.getSize(),
                bookLoanPage.getTotalElements(),
                bookLoanPage.getTotalPages(),
                bookLoanPage.isLast(),
                bookLoanPage.isFirst(),
                bookLoanPage.isEmpty()
        );
    }

    public int calculateOverdueDays(LocalDate dueDate, LocalDate today) {

        if (today.isBefore(dueDate) || today.equals(dueDate)) {

            return 0;
        }

        return (int) ChronoUnit.DAYS.between(dueDate, today);
    }
}
