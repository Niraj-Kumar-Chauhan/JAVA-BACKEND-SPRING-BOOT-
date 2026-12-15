package in.nirajarmy.LibraryManagementSystem.mapper;


import in.nirajarmy.LibraryManagementSystem.model.SubscriptionPlan;
import in.nirajarmy.LibraryManagementSystem.payload.dto.SubscriptionPlanDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionPlanMapper {


    public SubscriptionPlanDTO toDTO (SubscriptionPlan plan) {

        if (plan == null) {

            return null;
        }

        SubscriptionPlanDTO planDTO = new SubscriptionPlanDTO();

        planDTO.setId(plan.getId());
        planDTO.setPlanCode(plan.getPlanCode());
        planDTO.setName(plan.getName());
        planDTO.setDescription(plan.getDescription());
        planDTO.setDurationDays(plan.getDurationDays());
        planDTO.setPrice(plan.getPrice());
        planDTO.setCurrency(plan.getCurrency());
        planDTO.setMaxBooksAllowed(plan.getMaxBooksAllowed());
        planDTO.setMaxDaysPerBook(plan.getMaxDaysPerBook());
        planDTO.setDisplayOrder(plan.getDisplayOrder());
        planDTO.setIsActive(plan.getIsActive());
        planDTO.setIsFeatured(plan.getIsFeatured());
        planDTO.setBadgeText(plan.getBadgeText());
        planDTO.setAdminNotes(plan.getAdminNotes());
        planDTO.setCreatedAt(plan.getCreatedAt());
        planDTO.setUpdatedAt(plan.getUpdatedAt());
        planDTO.setCreatedBy(plan.getCreatedBy());
        planDTO.setUpdatedBy(plan.getUpdatedBy());

        return planDTO;
    }

    public SubscriptionPlan toEntity (SubscriptionPlanDTO planDTO) {

        if (planDTO == null) {

            return null;
        }

        SubscriptionPlan plan = new SubscriptionPlan();

        plan.setId(planDTO.getId());
        plan.setPlanCode(planDTO.getPlanCode());
        plan.setName(planDTO.getName());
        plan.setDescription(planDTO.getDescription());
        plan.setDurationDays(planDTO.getDurationDays());
        plan.setPrice(planDTO.getPrice());
        plan.setMaxBooksAllowed(planDTO.getMaxBooksAllowed());
        plan.setMaxDaysPerBook(planDTO.getMaxDaysPerBook());

        plan.setDisplayOrder(
                planDTO.getDisplayOrder() != null ? planDTO.getDisplayOrder() : 0
        );

        plan.setIsActive(planDTO.getIsActive() != null ? planDTO.getIsActive() : true);

        plan.setIsFeatured(
                planDTO.getIsFeatured() != null ? planDTO.getIsFeatured() : false
        );

        plan.setBadgeText(planDTO.getBadgeText());
        plan.setAdminNotes(planDTO.getAdminNotes());
        plan.setCreatedBy(planDTO.getCreatedBy());
        plan.setUpdatedBy(planDTO.getUpdatedBy());

        return plan;
    }

    public void updateEntity (SubscriptionPlan plan, SubscriptionPlanDTO planDTO) {

        if (plan == null || planDTO == null) {

            return;
        }

        if (planDTO.getName() != null) {
            plan.setName(planDTO.getName());
        }

        if (planDTO.getDescription() != null) {

            plan.setDescription(planDTO.getDescription());
        }

        if (planDTO.getDurationDays() != null) {

            plan.setDurationDays(planDTO.getDurationDays());
        }

        if (planDTO.getPrice() != null) {

            plan.setPrice(planDTO.getPrice());
        }

        if (planDTO.getCurrency() != null) {

            plan.setCurrency(planDTO.getCurrency());
        }

        if (planDTO.getMaxBooksAllowed() != null) {

            plan.setMaxBooksAllowed(planDTO.getMaxBooksAllowed());
        }

        if (planDTO.getMaxDaysPerBook() != null) {

            plan.setMaxDaysPerBook(planDTO.getMaxDaysPerBook());
        }

        if (planDTO.getDisplayOrder() != null) {

            plan.setDisplayOrder(planDTO.getDisplayOrder());
        }

        if (planDTO.getIsActive() != null) {

            plan.setDisplayOrder(planDTO.getDisplayOrder());
        }

        if (planDTO.getIsFeatured() != null) {

            plan.setIsFeatured(planDTO.getIsFeatured());
        }

        if (planDTO.getBadgeText() != null) {

            plan.setBadgeText(planDTO.getBadgeText());
        }

        if (planDTO.getAdminNotes() != null) {

            plan.setAdminNotes(planDTO.getAdminNotes());
        }

        if (planDTO.getUpdatedBy() != null) {

            plan.setUpdatedBy(planDTO.getUpdatedBy());
        }

    }

}
