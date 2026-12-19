package in.nirajarmy.LibraryManagementSystem.mapper;


import in.nirajarmy.LibraryManagementSystem.model.BookReview;
import in.nirajarmy.LibraryManagementSystem.payload.dto.BookReviewDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class BookReviewMapper {

    public BookReviewDTO toDTO (BookReview bookReview) {

        if (bookReview == null) {

            return null;
        }

        return BookReviewDTO.builder()
                .id(bookReview.getId())
                .userId(bookReview.getUser().getId())
                .userName(bookReview.getUser().getFullName())
                .bookId(bookReview.getBook().getId())
                .bookTitle(bookReview.getBook().getTitle())
                .rating(bookReview.getRating())
                .reviewText(bookReview.getReviewText())
                .title(bookReview.getTitle())
                .createdAt(bookReview.getCreatedAt())
                .updatedAt(bookReview.getUpdatedAt())
                .build();
    }
}
