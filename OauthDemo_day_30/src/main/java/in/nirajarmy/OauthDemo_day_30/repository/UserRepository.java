package in.nirajarmy.OauthDemo_day_30.repository;

import in.nirajarmy.OauthDemo_day_30.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByProviderAndProviderSubject
            (
                    String provider, String providerSubject
            );

    Optional<User> findByEmail(String email);

}
