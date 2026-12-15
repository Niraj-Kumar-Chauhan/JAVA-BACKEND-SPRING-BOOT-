package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.model.SubscriptionPlan;
import in.nirajarmy.LibraryManagementSystem.payload.dto.SubscriptionPlanDTO;

import java.util.List;

public interface SubscriptionPlanService {

    SubscriptionPlanDTO createSubscriptionPlan (SubscriptionPlanDTO req) throws Exception, UserException;

    SubscriptionPlanDTO updateSubscriptionPlan (Long planId, SubscriptionPlanDTO planDTO) throws Exception, UserException;

    void deleteSubscriptionPlan (Long planId) throws Exception;

    List<SubscriptionPlanDTO> getAllSubscriptionPlan ();

    SubscriptionPlan getBySubscriptionPlanCode(String planCode) throws Exception;
}
