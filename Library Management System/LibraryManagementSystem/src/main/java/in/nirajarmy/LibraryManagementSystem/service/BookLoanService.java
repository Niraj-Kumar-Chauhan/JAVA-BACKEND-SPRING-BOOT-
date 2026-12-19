package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.domain.BookLoanStatus;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookLoanDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.BookLoanSearchRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.CheckinRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.CheckoutRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.RenewalRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;

public interface BookLoanService {

    BookLoanDTO checkoutBook (CheckoutRequest checkoutRequest)
            throws UserException, Exception;

    BookLoanDTO checkoutBookForUser
            (Long userId, CheckoutRequest checkoutRequest)
            throws Exception, UserException;

    BookLoanDTO checkInBook (CheckinRequest checkinRequest)
            throws UserException, Exception;

    BookLoanDTO renewCheckout (RenewalRequest renewalRequest)
            throws Exception;

    PageResponse<BookLoanDTO> getMyBookLoans
            (BookLoanStatus status, int page, int size)
            throws UserException;

    PageResponse<BookLoanDTO> getBookLoans (BookLoanSearchRequest request);

    int updateOverdueBookLoan ();
}
