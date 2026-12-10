package in.nirajarmy.LibraryManagementSystem.payload.dto;

import in.nirajarmy.LibraryManagementSystem.domain.FineStatus;
import in.nirajarmy.LibraryManagementSystem.domain.FineType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FineDTO {

    private Long id;

    @NotNull(message = "Book loan ID is mandatory")
    private Long bookLoanId;

    private String bookTitle;

    private String bookIsbn;

    @NotNull(message = "User ID is mandatory")
    private Long userId;

    private String userName;

    private String userEmail;

    @NotNull(message = "Fine type is mandatory")
    private FineType type;

    @NotNull(message = "fine amount is mandatory")
    @PositiveOrZero(message = "fine amount cannot be negative")
    private Long amount;

    @PositiveOrZero(message = "amount paid cannot be negative")
    private Long amountPaid;

    private Long amountOutstanding;

    @NotNull(message = "fine status is mandatory")
    private FineStatus status;

    private String reason;

    private String notes;

    // waiver information
    private Long waivedByUserId;

    private String waivedByUserName;

    private LocalDateTime waivedAt;

    private String waiverReason;

    // payment information
    private LocalDateTime paidAt;

    private Long processedByUserId;

    private String processedByUserName;

    private String transactionId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
