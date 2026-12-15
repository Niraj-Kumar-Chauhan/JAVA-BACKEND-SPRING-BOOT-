package in.nirajarmy.LibraryManagementSystem.service.Impl;

import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.mapper.SubscriptionPlanMapper;
import in.nirajarmy.LibraryManagementSystem.model.SubscriptionPlan;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.SubscriptionPlanDTO;
import in.nirajarmy.LibraryManagementSystem.repository.SubscriptionPlanRepository;
import in.nirajarmy.LibraryManagementSystem.service.SubscriptionPlanService;
import in.nirajarmy.LibraryManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class SubscriptionPlanServiceImpl implements SubscriptionPlanService {

    private final SubscriptionPlanRepository planRepository;

    private final SubscriptionPlanMapper planMapper;

    private final UserService userService;

    @Override
    public SubscriptionPlanDTO createSubscriptionPlan(SubscriptionPlanDTO req)
            throws Exception, UserException {

        if (planRepository.existsByPlanCode(req.getPlanCode())) {

            throw new Exception("plan code already exist");
        }

        SubscriptionPlan plan = planMapper.toEntity(req);

        User currentUser = userService.getCurrentUser();

        plan.setCreatedBy(currentUser.getFullName());

        plan.setUpdatedBy(currentUser.getFullName());

        SubscriptionPlan savePlan = planRepository.save(plan);

        return planMapper.toDTO(savePlan);
    }

    @Override
    public SubscriptionPlanDTO updateSubscriptionPlan
            (Long planId, SubscriptionPlanDTO planDTO) throws Exception, UserException {

        SubscriptionPlan existingPlan = planRepository.findById(planId)
                .orElseThrow(
                        () -> new Exception("plan not found")
                );

        planMapper.updateEntity(existingPlan, planDTO);

        User currentUser = userService.getCurrentUser();

        existingPlan.setUpdatedBy(currentUser.getFullName());

        SubscriptionPlan updatedPlan = planRepository.save(existingPlan);

        return planMapper.toDTO(updatedPlan);
    }

    @Override
    public void deleteSubscriptionPlan(Long planId) throws Exception {

        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(
                        () -> new Exception("plan not found!")
                );

        planRepository.delete(plan);
    }

    @Override
    public List<SubscriptionPlanDTO> getAllSubscriptionPlan() {

        List<SubscriptionPlan> planList = planRepository.findAll();

        return planList.stream()
                .map(planMapper::toDTO)
                .collect(Collectors.toList() );
    }

    @Override
    public SubscriptionPlan getBySubscriptionPlanCode(String subscriptionPlanCode)
            throws Exception {

        SubscriptionPlan plan = planRepository.findByPlanCode(subscriptionPlanCode);

        if (plan == null) {

            throw new Exception("subscription plan not found");
        }

        return plan;
    }
}
