package in.nirajarmy.LibraryManagementSystem.repository;

import in.nirajarmy.LibraryManagementSystem.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

}
