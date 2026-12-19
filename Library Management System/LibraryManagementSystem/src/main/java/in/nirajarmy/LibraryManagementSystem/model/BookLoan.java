package in.nirajarmy.LibraryManagementSystem.model;


import in.nirajarmy.LibraryManagementSystem.domain.BookLoanStatus;
import in.nirajarmy.LibraryManagementSystem.domain.BookLoanType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
public class BookLoan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(nullable = false)
    @ManyToOne
    private User user;

    @JoinColumn(nullable = false)
    @ManyToOne
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookLoanType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookLoanStatus status;

    private LocalDate dueDate;

    @Column(nullable = false)
    private LocalDate checkoutDate;

    private LocalDate returnDate;

    @Column(nullable = false)
    private Integer renewalCount = 0;

    @Column(nullable = false)
    private Integer maxRenewals = 2;

    // fine TODO

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private Boolean isOverdue = false;

    @Column(nullable = false)
    private Integer overdueDays = 0;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public boolean isActive () {

        return status == BookLoanStatus.CHECKED_OUT
                || status == BookLoanStatus.OVERDUE;
    }

    public boolean canRenew() {

        return status == BookLoanStatus.CHECKED_OUT
                && !isOverdue
                && renewalCount < maxRenewals;
    }
}
