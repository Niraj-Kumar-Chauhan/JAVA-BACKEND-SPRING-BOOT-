package in.nirajarmy.LibraryManagementSystem.controller;


import in.nirajarmy.LibraryManagementSystem.exception.SubscriptionException;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.SubscriptionDTO;
import in.nirajarmy.LibraryManagementSystem.payload.response.ApiResponse;
import in.nirajarmy.LibraryManagementSystem.payload.response.PaymentInitiateResponse;
import in.nirajarmy.LibraryManagementSystem.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;


    @PostMapping("/subscribe")
    public ResponseEntity<?> subscribe(
            @RequestBody SubscriptionDTO subscriptionDTO
    ) throws UserException, Exception {

        System.out.println("subscribe plan");
        PaymentInitiateResponse dto = subscriptionService.subscribe(subscriptionDTO);

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/user/active")
    public ResponseEntity<?> getUsersActiveSubscription
            (@RequestParam(required = false) Long userId)
            throws SubscriptionException, UserException {

        SubscriptionDTO dto = subscriptionService.getUserActiveSubscription(userId);

        return ResponseEntity.ok(dto);
    }


    @GetMapping("/admin")
    public ResponseEntity<?> getAllSubscriptions() {

        int page = 0;
        int size = 10;

        Pageable pageable = PageRequest.of(page, size);

        List<SubscriptionDTO> dtoList =
                subscriptionService.getAllSubscriptions(pageable);

        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/admin/deactivate-expired")
    public ResponseEntity<ApiResponse> deactivateExpiredSubscriptions()
            throws Exception {

        subscriptionService.deactivateExpireSubscriptions();

        ApiResponse response = new ApiResponse("task done", true);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/cancel/{subscriptionId}")
    public ResponseEntity<?> cancelSubscription(
            @PathVariable Long subscriptionId,
            @RequestBody(required = false) String reason
    ) throws SubscriptionException {

        SubscriptionDTO subscription =
                subscriptionService.cancelSubscription(subscriptionId, reason);

        return ResponseEntity.ok(subscription);
    }

    @PostMapping("/activate")
    public ResponseEntity<?> activateSubscription(
            @RequestParam Long subscriptionId,
            @RequestParam Long paymentId
    ) throws SubscriptionException {

        System.out.println("In activate subscription");

        SubscriptionDTO subscription =
                subscriptionService.activateSubscription(subscriptionId, paymentId);

        return ResponseEntity.ok(subscription);
    }
}
