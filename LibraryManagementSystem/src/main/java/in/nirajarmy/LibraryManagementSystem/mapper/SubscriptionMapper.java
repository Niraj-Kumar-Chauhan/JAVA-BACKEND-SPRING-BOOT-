package in.nirajarmy.LibraryManagementSystem.mapper;


import in.nirajarmy.LibraryManagementSystem.exception.SubscriptionException;
import in.nirajarmy.LibraryManagementSystem.model.Subscription;
import in.nirajarmy.LibraryManagementSystem.model.SubscriptionPlan;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.SubscriptionDTO;
import in.nirajarmy.LibraryManagementSystem.repository.SubscriptionPlanRepository;
import in.nirajarmy.LibraryManagementSystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SubscriptionMapper {

    private final UserRepository userRepository;

    private final SubscriptionPlanRepository planRepository;

    public SubscriptionDTO toDTO(Subscription subscription) {

        if (subscription == null) {

            return null;
        }

        SubscriptionDTO dto = new SubscriptionDTO();

        dto.setId(subscription.getId());

        if (subscription.getUser() != null) {

            dto.setUserId(subscription.getUser().getId());
            dto.setUserName(subscription.getUser().getFullName());
            dto.setEmail(subscription.getUser().getEmail());
        }

        if (subscription.getPlan() != null) {

            dto.setPlanId(subscription.getPlan().getId());
        }

        dto.setPlanName(subscription.getPlanName());
        dto.setPlanCode(subscription.getPlanCode());
        dto.setPrice(subscription.getPrice());

        dto.setStartDate(subscription.getStartDate());
        dto.setEndDate(subscription.getEndDate());
        dto.setIsActive(subscription.getIsActive());
        dto.setMaxBooksAllowed(subscription.getMaxBooksAllowed());
        dto.setMaxDaysPerBook(subscription.getMaxDaysPerBook());
        dto.setAutoRenew(subscription.getAutoRenew());
        dto.setCancelledAt(subscription.getCancelledAt());
        dto.setCancellationReason(subscription.getCancellationReason());
        dto.setNotes(subscription.getNotes());
        dto.setCreatedAt(subscription.getCreatedAt());
        dto.setUpdatedAt(subscription.getUpdatedAt());

        dto.setDaysRemaining(subscription.getRemainingDays());
        dto.setIsValid(subscription.isValid());
        dto.setIsExpired(subscription.isExpired());

        return dto;
    }

    public Subscription toEntity
            (
                    SubscriptionDTO dto,
                    SubscriptionPlan plan,
                    User user
            )
            throws SubscriptionException {

        if (dto == null) {

            return null;
        }

        Subscription subscription = new Subscription();

        subscription.setId(dto.getId());
        subscription.setPlan(plan);
        subscription.setUser(user);

        subscription.setNotes(dto.getNotes());
        subscription.setAutoRenew(dto.getAutoRenew());

        return subscription;

    }

    public List<SubscriptionDTO> toDTOList (List<Subscription> subscriptions) {

        return subscriptions.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}
