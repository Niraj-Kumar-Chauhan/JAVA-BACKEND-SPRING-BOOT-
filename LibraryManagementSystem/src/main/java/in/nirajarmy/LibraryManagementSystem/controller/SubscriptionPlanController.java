package in.nirajarmy.LibraryManagementSystem.controller;


import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.SubscriptionPlanDTO;
import in.nirajarmy.LibraryManagementSystem.payload.response.ApiResponse;
import in.nirajarmy.LibraryManagementSystem.service.SubscriptionPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subscription-plans")
public class SubscriptionPlanController {

    private final SubscriptionPlanService subscriptionPlanService;

    @GetMapping
    public ResponseEntity<?> getAllSubscriptionPlans () {

        List<SubscriptionPlanDTO> planDTOS =
                subscriptionPlanService.getAllSubscriptionPlan();

        return ResponseEntity.ok(planDTOS);
    }

    @PostMapping("/admin/create")
    public ResponseEntity<SubscriptionPlanDTO> createSubscriptionPlan
            (
                   @Valid @RequestBody SubscriptionPlanDTO subscriptionPlanDTO
            ) throws UserException, Exception {

        SubscriptionPlanDTO resPlanDTO =
                subscriptionPlanService
                        .createSubscriptionPlan(subscriptionPlanDTO);

        return ResponseEntity.ok(resPlanDTO);
    }

    @PutMapping("/admin/{planId}")
    public ResponseEntity<SubscriptionPlanDTO> updateSubscriptionPlan
            (
                    @PathVariable Long planId,
                    @RequestBody SubscriptionPlanDTO subscriptionPlanDTO
            ) throws UserException, Exception {

        SubscriptionPlanDTO resPlanDTO =
                subscriptionPlanService
                        .updateSubscriptionPlan(planId, subscriptionPlanDTO);

        return ResponseEntity.ok(resPlanDTO);
    }

    @DeleteMapping("/admin/delete/{planId}")
    public ResponseEntity<?> deleteSubscriptionPlan (@PathVariable Long planId)
            throws Exception {

        subscriptionPlanService.deleteSubscriptionPlan(planId);

        ApiResponse apiResponse =
                new ApiResponse("plan deleted successfully", true);

        return ResponseEntity.ok(apiResponse);
    }
}
