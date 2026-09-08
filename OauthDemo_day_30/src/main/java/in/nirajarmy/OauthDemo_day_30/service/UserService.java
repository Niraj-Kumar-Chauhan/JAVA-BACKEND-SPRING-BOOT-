package in.nirajarmy.OauthDemo_day_30.service;


import in.nirajarmy.OauthDemo_day_30.dto.LoginUserRequestDto;
import in.nirajarmy.OauthDemo_day_30.dto.LoginUserResponseDto;
import in.nirajarmy.OauthDemo_day_30.dto.RegisterUserRequestDto;
import in.nirajarmy.OauthDemo_day_30.dto.RegisterUserResponseDto;
import in.nirajarmy.OauthDemo_day_30.entity.User;
import in.nirajarmy.OauthDemo_day_30.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;

    public UserService
            (
                    UserRepository userRepository,
                    PasswordEncoder passwordEncoder
            ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerOrUpdate(String provider, OidcUser oidcUser) {

        String providerSubject = oidcUser.getSubject();

        String name = oidcUser.getClaimAsString("name");

        String email = oidcUser.getEmail();

        Optional<User> existingUser
                = userRepository.findByProviderAndProviderSubject(provider, providerSubject);

        if (existingUser.isPresent()) {
            User user = existingUser.get();

            user.setUsername(name);

            user.setEmail(email);

            return user;
        }

        User newUser = new User(name, email, provider, providerSubject);

        return userRepository.save(newUser);
    }


    public RegisterUserResponseDto httpRegister(RegisterUserRequestDto requestDto) {

        if (userRepository.findByEmail(requestDto.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already registered");
        }

        User user = new User();

        user.setUsername(requestDto.getUsername());

        user.setEmail(requestDto.getEmail());

        user.setProvider("LOCAL");

        String encodedPassword = passwordEncoder.encode(requestDto.getPassword());

        user.setPassword(encodedPassword);

        userRepository.save(user);

        RegisterUserResponseDto responseDto = new RegisterUserResponseDto();

        responseDto.setUsername(requestDto.getUsername());

        responseDto.setMessage("user registered successfully");

        return responseDto;
    }


    public Optional<User> findByProviderAndSubject
            (
                    String provider, String subject
            ) {

        return userRepository.findByProviderAndProviderSubject
                (
                        provider, subject
                );
    }
}
