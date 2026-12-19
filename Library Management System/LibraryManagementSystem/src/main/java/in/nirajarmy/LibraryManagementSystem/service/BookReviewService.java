package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookReviewDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.CreateReviewRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.UpdateReviewRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;

public interface BookReviewService {

    BookReviewDTO createReview (CreateReviewRequest request)
            throws UserException, Exception;

    BookReviewDTO updateReview(Long reviewId, UpdateReviewRequest request)
            throws UserException, Exception;

    void deleteReview (Long reviewId) throws UserException, Exception;

    PageResponse<BookReviewDTO> getReviewsByBookId
            (Long bookId, int page, int size) throws Exception;
}
