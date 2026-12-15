package in.nirajarmy.LibraryManagementSystem.event.listener;


import in.nirajarmy.LibraryManagementSystem.exception.SubscriptionException;
import in.nirajarmy.LibraryManagementSystem.model.Payment;
import in.nirajarmy.LibraryManagementSystem.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class PaymentEventListener {

    private SubscriptionService subscriptionService;


    @Async
    @EventListener
    @Transactional
    public void handlePaymentSuccess (Payment payment) throws SubscriptionException {

        switch (payment.getPaymentType()) {

            case FINE:
            case LOST_BOOK_PENALTY:
            case DAMAGED_BOOK_PENALTY:
                break;

            case MEMBERSHIP:
                subscriptionService.activateSubscription
                        (
                                payment.getSubscription().getId(),
                                payment.getId()
                        );
        }
    }
}
