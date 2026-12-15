package in.nirajarmy.LibraryManagementSystem.service.Impl;

import in.nirajarmy.LibraryManagementSystem.domain.BookLoanStatus;
import in.nirajarmy.LibraryManagementSystem.domain.ReservationStatus;
import in.nirajarmy.LibraryManagementSystem.domain.UserRole;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.mapper.ReservationMapper;
import in.nirajarmy.LibraryManagementSystem.model.Book;
import in.nirajarmy.LibraryManagementSystem.model.Reservation;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.ReservationDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.CheckoutRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.ReservationRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.ReservationSearchRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.repository.BookLoanRepository;
import in.nirajarmy.LibraryManagementSystem.repository.BookRepository;
import in.nirajarmy.LibraryManagementSystem.repository.ReservationRepository;
import in.nirajarmy.LibraryManagementSystem.service.BookLoanService;
import in.nirajarmy.LibraryManagementSystem.service.ReservationService;
import in.nirajarmy.LibraryManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final BookLoanRepository bookLoanRepository;

    private final UserService userService;

    private final BookRepository bookRepository;

    private final ReservationRepository reservationRepository;

    private final ReservationMapper reservationMapper;

    private final BookLoanService bookLoanService;

    int MAX_RESERVATION = 5;

    @Override
    public ReservationDTO createReservation(ReservationRequest reservationRequest)
            throws UserException, Exception {

        User currentUser = userService.getCurrentUser();

        return createReservationForUser(currentUser.getId(), reservationRequest);
    }

    @Override
    public ReservationDTO createReservationForUser
            (Long userId, ReservationRequest reservationRequest)
            throws Exception, UserException {

        boolean alreadyHasLoan
                = bookLoanRepository.existsByUserIdAndBookIdAndStatus
                (
                        userId,
                        reservationRequest.getBookId(),
                        BookLoanStatus.CHECKED_OUT
                );

        if (alreadyHasLoan) {
            throw new Exception("you already have loan on this book");
        }

//        1. validate user exists
        User user = userService.getCurrentUser();

//        2. validate book exist
        Book book = bookRepository.findById(reservationRequest.getBookId())
                .orElseThrow(
                        () -> new Exception("book not found")
                );

//        3.
        if (reservationRepository.hashActiveReservation(userId, book.getId())) {

            throw new Exception("you have already reservation on this book");
        }

//       4 check if book is already available
        if (book.getAvailableCopies() > 0) {

            throw new Exception("book is already available");
        }

//        5. check user's active reservation limit
        long activeReservations
                = reservationRepository.countActiveReservationsByUser(userId);

        if (activeReservations > MAX_RESERVATION) {

            throw new Exception("you have reserved " + MAX_RESERVATION + " times");
        }

//        6. create reservation
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setBook(book);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setReservedAt(LocalDateTime.now());
        reservation.setNotificationSent(false);
        reservation.setNotes(reservationRequest.getNotes());

        long pendingCount = reservationRepository.countPendingReservationsByBook(
                book.getId()
        );

        reservation.setQueuePosition((int)pendingCount + 1);

        Reservation savedReservation = reservationRepository.save(reservation);

        return reservationMapper.toDTO(savedReservation);
    }

    @Override
    public ReservationDTO cancelReservation(Long reservationId)
            throws Exception, UserException {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(
                        () -> new Exception
                                ("Reservation not found with ID " + reservationId)
                );

        // verify current user owns this reservation (unless admin)
        User currentUser = userService.getCurrentUser();
        if (
                !reservation.getUser().getId().equals(currentUser.getId())
                && currentUser.getRole() != UserRole.ROLE_ADMIN
        ) {
            throw new Exception("You can only cancel your own reservations");
        }

        if (!reservation.getCanBeCancelled()) {

            throw new Exception(
                    "Reservation cannot be cancelled (current status: "
                            + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CANCELED);
        reservation.setCancelledAt(LocalDateTime.now());

        Reservation savedReservation = reservationRepository.save(reservation);

        return reservationMapper.toDTO(savedReservation);
    }

    @Override
    public ReservationDTO fulFillReservation(Long reservationId) throws Exception, UserException {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(
                        () -> new Exception
                                ("Reservation not found with ID " + reservationId)
                );

        if (reservation.getBook().getAvailableCopies() <= 0) {

            throw new Exception(
                    "Reservation is not available for pickup (current status: "
                            + reservation.getStatus() + ")");
        }

        reservation.setStatus(ReservationStatus.FULFILLED);
        reservation.setFulfilledAt(LocalDateTime.now());

        Reservation savedReservation = reservationRepository.save(reservation);

        CheckoutRequest checkoutRequest = new CheckoutRequest();
        checkoutRequest.setBookId(reservation.getBook().getId());
        checkoutRequest.setNotes("Assign Booked by Admin");

        bookLoanService.checkoutBookForUser
                (reservation.getUser().getId(), checkoutRequest);

        return reservationMapper.toDTO(reservation);
    }

    @Override
    public PageResponse<ReservationDTO> getMyReservations
            (ReservationSearchRequest searchRequest) throws UserException {

        User currentUser = userService.getCurrentUser();
        searchRequest.setUserId(currentUser.getId());
        return searchReservations(searchRequest);
    }

    @Override
    public PageResponse<ReservationDTO> searchReservations
            (ReservationSearchRequest searchRequest) {

        Pageable pageable = createPageable(searchRequest);

        Page<Reservation> reservationPage = reservationRepository
                .searchReservationsWithFilters(
                        searchRequest.getUserId(),
                        searchRequest.getBookId(),
                        searchRequest.getStatus(),
                        searchRequest.getActiveOnly() != null
                                ? searchRequest.getActiveOnly()
                                : false,
                        pageable
                );

        return buildPageResponse(reservationPage);
    }


    private PageResponse<ReservationDTO>
    buildPageResponse (Page<Reservation> reservationPage) {

        List<ReservationDTO> dtos = reservationPage.getContent().stream()
                .map(reservationMapper :: toDTO)
                .toList();

        PageResponse<ReservationDTO> response = new PageResponse<>();

        response.setContent(dtos);
        response.setPageNumber(reservationPage.getNumber());
        response.setPageSize(reservationPage.getSize());
        response.setTotalElement(reservationPage.getTotalElements());
        response.setTotalPages(reservationPage.getTotalPages());
        response.setLast(reservationPage.isLast());

        return response;
    }
    private Pageable createPageable (ReservationSearchRequest searchRequest) {

        Sort sort = "ASC".equalsIgnoreCase(searchRequest.getSortDirection())
                ? Sort.by(searchRequest.getSortBy()).ascending()
                : Sort.by(searchRequest.getSortBy()).descending();

        return PageRequest.of(searchRequest.getPage(), searchRequest.getSize(), sort);
    }
}
