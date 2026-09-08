package in.nirajarmy.OauthDemo_day_30.service;

import in.nirajarmy.OauthDemo_day_30.entity.CustomUserDetails;
import in.nirajarmy.OauthDemo_day_30.entity.User;
import in.nirajarmy.OauthDemo_day_30.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow
                        (
                                () -> new UsernameNotFoundException
                                        ("user not fount with this email")
                        );
        if (user.getPassword() == null) {
            throw new UsernameNotFoundException("Account uses social login, not a password");
        }

        return new CustomUserDetails(user);
    }
}
