package in.nirajarmy.LibraryManagementSystem.repository;

import in.nirajarmy.LibraryManagementSystem.model.SubscriptionPlan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionPlanRepository
        extends JpaRepository<SubscriptionPlan, Long> {

    boolean existsByPlanCode (String planCode);

    SubscriptionPlan findByPlanCode(String planCode);
}
