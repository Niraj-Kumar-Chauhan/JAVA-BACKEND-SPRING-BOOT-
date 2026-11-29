package in.nirajarmy.LibraryManagementSystem.repository;

import in.nirajarmy.LibraryManagementSystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);
}
