package in.nirajarmy.LibraryManagementSystem.payload.dto;


import in.nirajarmy.LibraryManagementSystem.domain.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationDTO {

    private Long id;

    // user information
    private Long userId;
    private String userName;
    private String userEmail;

    // Book Information
    private Long bookId;
    private String bookIsbn;
    private String bookAuthor;
    private String bookTitle;
    private Boolean isBookAvailable;

    // Reservation details
    private ReservationStatus status;
    private LocalDateTime reservedAt;
    private LocalDateTime availableAt;
    private LocalDateTime availableUntil;
    private LocalDateTime fulfilledAt;
    private LocalDateTime cancelledAt;
    private Integer queuePosition;
    private Boolean notificationSent;
    private String notes;

    // Timestamp
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // computed field
    private boolean isExpired;
    private boolean canBeCancelled;
    private Long hoursUntilExpiry; // hours remaining for pickup
}
