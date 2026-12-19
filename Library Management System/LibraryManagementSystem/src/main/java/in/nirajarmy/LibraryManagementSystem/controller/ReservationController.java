package in.nirajarmy.LibraryManagementSystem.controller;


import in.nirajarmy.LibraryManagementSystem.domain.ReservationStatus;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.ReservationDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.ReservationRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.ReservationSearchRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;


    @PostMapping
    public ResponseEntity<?> createReservation
            (@Valid @RequestBody ReservationRequest reservationRequest)
            throws UserException, Exception {

        ReservationDTO reservationDTO
                = reservationService.createReservation(reservationRequest);

        return ResponseEntity.ok(reservationDTO);
    }

    @PostMapping("/{userId}")
    public ResponseEntity<?> createReservationForUser
            (
                    @PathVariable Long userId,
                    @Valid @RequestBody ReservationRequest reservationRequest
            ) throws UserException, Exception {

        ReservationDTO reservationDTO = reservationService
                .createReservationForUser(userId, reservationRequest);

        return ResponseEntity.ok(reservationDTO);
    }

    @DeleteMapping("/{reservationId}")
    public ResponseEntity<?> cancelReservation(@PathVariable Long reservationId)
            throws UserException, Exception {

        ReservationDTO reservationDTO
                = reservationService.cancelReservation(reservationId);

        return ResponseEntity.ok(reservationDTO);
    }

    @PostMapping("/{reservationId}/fulfill")
    public ResponseEntity<?> fulFillReservation(@PathVariable Long reservationId)
            throws UserException, Exception {

        ReservationDTO reservationDTO
                = reservationService.fulFillReservation(reservationId);

        return ResponseEntity.ok(reservationDTO);
    }

    @GetMapping("/my")
    public ResponseEntity<PageResponse<ReservationDTO>> getMyReservation
            (
                    @RequestParam(required = false) ReservationStatus status,
                    @RequestParam(required = false) Boolean activeOnly,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "20") int size,
                    @RequestParam(defaultValue = "reservedAt") String sortBy,
                    @RequestParam(defaultValue = "DESC") String sortDirection
            )
            throws UserException {

        ReservationSearchRequest searchRequest = new ReservationSearchRequest();
        searchRequest.setStatus(status);
        searchRequest.setActiveOnly(activeOnly);
        searchRequest.setPage(page);
        searchRequest.setSize(size);
        searchRequest.setSortBy(sortBy);
        searchRequest.setSortDirection(sortDirection);

        PageResponse<ReservationDTO> reservations
                = reservationService.getMyReservations(searchRequest);

        return ResponseEntity.ok(reservations);
    }


    @GetMapping
    public ResponseEntity<PageResponse<ReservationDTO>> searchReservations (
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "reservedAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection
    ) {

        ReservationSearchRequest searchRequest = new ReservationSearchRequest();
        searchRequest.setUserId(userId);
        searchRequest.setBookId(bookId);
        searchRequest.setStatus(status);
        searchRequest.setActiveOnly(activeOnly);
        searchRequest.setPage(page);
        searchRequest.setSize(size);
        searchRequest.setSortBy(sortBy);
        searchRequest.setSortDirection(sortDirection);

        PageResponse<ReservationDTO> reservations
                = reservationService.searchReservations(searchRequest);

        return ResponseEntity.ok(reservations);
    }
}
