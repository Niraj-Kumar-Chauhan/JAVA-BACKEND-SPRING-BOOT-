package in.nirajarmy.LibraryManagementSystem.controller;


import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookReviewDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.CreateReviewRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.UpdateReviewRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.ApiResponse;
import in.nirajarmy.LibraryManagementSystem.payload.response.PageResponse;
import in.nirajarmy.LibraryManagementSystem.service.BookReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reviews")
public class BookReviewController {

    private final BookReviewService bookReviewService;


    @PostMapping
    public ResponseEntity<?> createReview
            (@Valid @RequestBody CreateReviewRequest request)
            throws UserException, Exception {

        BookReviewDTO bookReviewDTO = bookReviewService.createReview(request);

        return ResponseEntity.ok(bookReviewDTO);
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<?> updateReview
            (
                    @PathVariable Long bookId,
                    @Valid @RequestBody UpdateReviewRequest request
            ) throws UserException, Exception {

        BookReviewDTO bookReviewDTO = bookReviewService.updateReview(bookId, request);

        return ResponseEntity.ok(bookReviewDTO);
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<ApiResponse> deleteReview(@PathVariable Long reviewId)
            throws UserException, Exception {

        bookReviewService.deleteReview(reviewId);

        return ResponseEntity
                .ok(
                        new ApiResponse
                                (
                                        "Review deleted successfully",
                                        true
                                )
                );
    }


    @GetMapping("/book/{bookId}")
    public ResponseEntity<?> getReviewsByBook
            (
                    @PathVariable Long bookId,
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size
            ) throws Exception {

        PageResponse<BookReviewDTO> pageResponse
                = bookReviewService.getReviewsByBookId(bookId, page, size);

        return ResponseEntity.ok(pageResponse);
    }
}
