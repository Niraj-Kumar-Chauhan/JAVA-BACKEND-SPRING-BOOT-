package in.nirajarmy.LibraryManagementSystem.service.Impl;

import in.nirajarmy.LibraryManagementSystem.domain.PaymentGateway;
import in.nirajarmy.LibraryManagementSystem.domain.PaymentType;
import in.nirajarmy.LibraryManagementSystem.exception.SubscriptionException;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.mapper.SubscriptionMapper;
import in.nirajarmy.LibraryManagementSystem.model.Subscription;
import in.nirajarmy.LibraryManagementSystem.model.SubscriptionPlan;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.SubscriptionDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.PaymentInitiateRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.PaymentInitiateResponse;
import in.nirajarmy.LibraryManagementSystem.repository.SubscriptionPlanRepository;
import in.nirajarmy.LibraryManagementSystem.repository.SubscriptionRepository;
import in.nirajarmy.LibraryManagementSystem.service.PaymentService;
import in.nirajarmy.LibraryManagementSystem.service.SubscriptionService;
import in.nirajarmy.LibraryManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    private final SubscriptionPlanRepository subscriptionPlanRepository;

    private final SubscriptionMapper subscriptionMapper;

    private final UserService userService;

    private final PaymentService paymentService;

    @Override
    public PaymentInitiateResponse subscribe(SubscriptionDTO subscriptionDTO)
            throws UserException, Exception {

        User user = userService.getCurrentUser();

        SubscriptionPlan plan =
                subscriptionPlanRepository.findById(subscriptionDTO.getPlanId())
                        .orElseThrow(
                                () -> new Exception("plan not found!")
                        );

        Subscription subscription =
                subscriptionMapper.toEntity(subscriptionDTO, plan, user);

        subscription.initializeFromPlan();

        subscription.setIsActive(false);

        Subscription saveSubscription = subscriptionRepository.save(subscription);

        // create payment (TODO)
        PaymentInitiateRequest paymentInitiateRequest =
                PaymentInitiateRequest.builder()
                        .userId(user.getId())
                        .subscriptionId(subscription.getId())
                        .paymentType(PaymentType.MEMBERSHIP)
                        .gateway(PaymentGateway.RAZORPAY)
                        .amount(subscription.getPrice())
                        .description("Library Subscription - " + plan.getName())
                        .build();

        return paymentService.initiatePayment(paymentInitiateRequest);
    }

    @Override
    public SubscriptionDTO getUserActiveSubscription(Long userId)
            throws UserException, SubscriptionException {

        User user = userService.getCurrentUser();

        Subscription subscription = subscriptionRepository
                .findActiveSubscriptionByUserId(user.getId(), LocalDate.now())
                .orElseThrow(
                        () -> new SubscriptionException("no active subscription found!")
                );

        return subscriptionMapper.toDTO(subscription);
    }

    @Override
    public SubscriptionDTO cancelSubscription(Long subscriptionId, String reason)
            throws SubscriptionException {

        Subscription subscription =
                subscriptionRepository.findById(subscriptionId)
                        .orElseThrow(
                                () -> new SubscriptionException("subscription" +
                                        " not found with ID" + subscriptionId)
                        );

        if (!subscription.getIsActive()) {

            throw new SubscriptionException("subscription is already inactive");
        }

        subscription.setIsActive(false);
        subscription.setCancelledAt(LocalDateTime.now());
        subscription.setCancellationReason(reason != null ? reason : "cancelled by user");

        subscription = subscriptionRepository.save(subscription);

        return subscriptionMapper.toDTO(subscription);
    }

    @Override
    public SubscriptionDTO activateSubscription(Long subscriptionId, Long paymentId)
            throws SubscriptionException {

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(
                        () -> new SubscriptionException(
                                "subscription not found by id!"
                        )
                );

        //verify payment (TODO)

        subscription.setIsActive(true);

        subscription = subscriptionRepository.save(subscription);

        return subscriptionMapper.toDTO(subscription);
    }

    @Override
    public List<SubscriptionDTO> getAllSubscriptions(Pageable pageable) {

        List<Subscription> subscriptions = subscriptionRepository.findAll();

        return subscriptions.stream()
                .map(subscriptionMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void deactivateExpireSubscriptions() throws Exception {

        List<Subscription> expiredSubscriptions =
                subscriptionRepository
                        .findExpiredActiveSubscriptions(LocalDate.now());

        for (Subscription subscription : expiredSubscriptions) {

            subscription.setIsActive(false);

            subscriptionRepository.save(subscription);
        }
    }
}
