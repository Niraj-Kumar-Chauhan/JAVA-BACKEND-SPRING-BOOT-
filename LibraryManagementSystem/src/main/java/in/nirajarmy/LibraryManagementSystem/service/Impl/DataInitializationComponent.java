package in.nirajarmy.LibraryManagementSystem.service.Impl;


import in.nirajarmy.LibraryManagementSystem.domain.AuthProvider;
import in.nirajarmy.LibraryManagementSystem.domain.UserRole;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializationComponent implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    @Override
    public void run (String ...args) {
        initializeAdminUser();
    }

    private void initializeAdminUser () {

        String adminEmail = "codewithzosh@gmail.com";

        String adminPassword = "codewithzosh";

        if (userRepository.findByEmail(adminEmail) == null) {

            User user = User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .fullName("code with zosh")
                    .role(UserRole.ROLE_ADMIN)
                    .authProvider(AuthProvider.LOCAL)
                    .build();

            User admin = userRepository.save(user);
        }
    }
}
