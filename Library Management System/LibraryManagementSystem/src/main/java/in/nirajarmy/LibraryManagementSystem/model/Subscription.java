package in.nirajarmy.LibraryManagementSystem.model;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(nullable = false)
    private SubscriptionPlan plan;

    private String planName;

    private String planCode;

    private Long price;

    @Column(nullable = false)
    private Integer maxBooksAllowed;

    @Column(nullable = false)
    private Integer maxDaysPerBook;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private Boolean isActive = true;

    private Boolean autoRenew;

    private LocalDateTime cancelledAt;

    private String cancellationReason;

    private String notes;

    @CreationTimestamp
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public boolean isValid () {

        if (!isActive) {
            return false;
        }

        LocalDate today = LocalDate.now();

        return !today.isBefore(startDate) && !today.isAfter(endDate);

    }

    public boolean isExpired() {
        return endDate != null
                && LocalDate.now().isAfter(endDate);
    }


    public long getRemainingDays() {

        if (endDate == null || isExpired()) {
            return 0;
        }

        return ChronoUnit.DAYS.between(
                LocalDate.now(),
                endDate
        );
    }


    public void calculateEndDate () {

        if (plan != null && startDate != null) {

            endDate = startDate.plusDays(plan.getDurationDays());
        }
    }

    public void initializeFromPlan () {

        if (plan != null) {

            this.planName = plan.getName();

            this.planCode = plan.getPlanCode();

            this.price = plan.getPrice();

            this.maxBooksAllowed = plan.getMaxBooksAllowed();

            this.maxDaysPerBook = plan.getMaxDaysPerBook();

            if (startDate == null) {

                this.startDate = LocalDate.now();
            }
        }
        calculateEndDate();
    }
}
