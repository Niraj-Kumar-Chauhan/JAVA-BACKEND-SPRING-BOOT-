package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.exception.SubscriptionException;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.SubscriptionDTO;
import in.nirajarmy.LibraryManagementSystem.payload.response.PaymentInitiateResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SubscriptionService {

    PaymentInitiateResponse subscribe (SubscriptionDTO subscriptionDTO)
            throws UserException, Exception;

    SubscriptionDTO getUserActiveSubscription (Long userId)
            throws UserException, SubscriptionException;

    SubscriptionDTO cancelSubscription(Long subscriptionId, String reason)
            throws SubscriptionException;

    SubscriptionDTO activateSubscription (Long subscriptionId, Long paymentId)
            throws SubscriptionException;

    List<SubscriptionDTO> getAllSubscriptions (Pageable pageable);

    void deactivateExpireSubscriptions () throws Exception;

}
