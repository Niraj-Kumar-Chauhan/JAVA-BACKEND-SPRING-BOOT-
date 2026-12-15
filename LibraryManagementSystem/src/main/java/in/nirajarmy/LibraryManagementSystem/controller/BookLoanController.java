package in.nirajarmy.LibraryManagementSystem.controller;

import in.nirajarmy.LibraryManagementSystem.domain.BookLoanStatus;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.model.BookLoan;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookLoanDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.BookLoanSearchRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.CheckinRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.CheckoutRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.RenewalRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.ApiResponse;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.service.BookLoanService;
import in.nirajarmy.LibraryManagementSystem.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("api/book-loans")
public class BookLoanController {

    private final BookLoanService bookLoanService;

    private final UserService userService;

    @PostMapping("/checkout")
    public ResponseEntity<?> checkoutBook
            (@Valid @RequestBody CheckoutRequest checkoutRequest)
            throws UserException, Exception {

        BookLoanDTO bookLoanDTO = bookLoanService.checkoutBook(checkoutRequest);

        return new ResponseEntity<>(bookLoanDTO, HttpStatus.CREATED);
    }

    @PostMapping("/checkout/user/{userId}")
    public ResponseEntity<?> checkoutBookForUser
            (
                    @PathVariable Long userId,
                    @Valid @RequestBody CheckoutRequest checkoutRequest
            ) throws UserException, Exception {

        BookLoanDTO bookLoanDTO = bookLoanService
                .checkoutBookForUser(userId, checkoutRequest);

        return new ResponseEntity<>(bookLoanDTO, HttpStatus.CREATED);
    }

    @PostMapping("/checkin")
    public ResponseEntity<?> checkin(@Valid @RequestBody CheckinRequest checkinRequest)
            throws UserException, Exception {

        BookLoanDTO bookLoanDTO = bookLoanService.checkInBook(checkinRequest);

        return new ResponseEntity<>(bookLoanDTO, HttpStatus.OK);
    }


    @PostMapping("/renew")
    public ResponseEntity<?> renew
            (@Valid @RequestBody RenewalRequest renewalRequest) throws Exception {

        BookLoanDTO bookLoanDTO = bookLoanService.renewCheckout(renewalRequest);

        return new ResponseEntity<>(bookLoanDTO, HttpStatus.OK);
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyBookLoans
            (
                    @RequestParam(required = false) BookLoanStatus status,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "20") int size
            ) throws UserException {

        PageResponse<BookLoanDTO> bookLoans =
                bookLoanService.getMyBookLoans(status, page, size);

        return ResponseEntity.ok(bookLoans);
    }

    @GetMapping("/search")
    public ResponseEntity<?> getBookLoans
            (@Valid @RequestBody BookLoanSearchRequest bookLoanSearchRequest) {

        PageResponse<BookLoanDTO> bookLoans =
                bookLoanService.getBookLoans(bookLoanSearchRequest);

        return ResponseEntity.ok(bookLoans);
    }

    @PostMapping("/admin/update-overdue")
    public ResponseEntity<?> updateOverdueBookLoans () {

        int updateCount = bookLoanService.updateOverdueBookLoan();

        return ResponseEntity.ok(
                new ApiResponse(
                        "overdue book loans are updated", true));
    }
}
