package in.nirajarmy.LibraryManagementSystem.payload.request;


import in.nirajarmy.LibraryManagementSystem.domain.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationSearchRequest {

    private Long userId;

    private Long bookId;

    private ReservationStatus status;

    // active only (PENDING or AVAILABLE)
    private Boolean activeOnly;

    // pagination
    private int page = 0;
    private int size = 20;

    // sorting
    private String sortBy = "reservedAt"; // reservedAt, availableAt, queuePosition, status

    private String sortDirection = "DESC"; // ASC or DESC


}
