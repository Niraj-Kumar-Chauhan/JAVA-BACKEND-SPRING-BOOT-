package in.nirajarmy.LibraryManagementSystem.service.Impl;

import in.nirajarmy.LibraryManagementSystem.configurations.JwtProvider;
import in.nirajarmy.LibraryManagementSystem.domain.UserRole;
import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.mapper.UserMapper;
import in.nirajarmy.LibraryManagementSystem.model.PasswordResetToken;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.UserDTO;
import in.nirajarmy.LibraryManagementSystem.payload.response.AuthResponse;
import in.nirajarmy.LibraryManagementSystem.repository.PasswordResetTokenRepository;
import in.nirajarmy.LibraryManagementSystem.repository.UserRepository;
import in.nirajarmy.LibraryManagementSystem.service.AuthService;
import in.nirajarmy.LibraryManagementSystem.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtProvider jwtProvider;

    private final UserMapper userMapper;

    private final PasswordResetTokenRepository passwordResetTokenRepository;

    private final CustomUserServiceImpl customUserServiceImpl;

    private final EmailService emailService;

    @Override
    public AuthResponse login(String username, String password) throws UserException {

        Authentication authentication = authenticate(username, password);

        SecurityContextHolder.getContext().setAuthentication(authentication);

//        Collection<? extends GrantedAuthority> authorities =
//                authentication.getAuthorities();
//
//        String role = authorities.iterator().next().getAuthority();

        String token = jwtProvider.generateToken(authentication);

        User user = userRepository.findByEmail(username);

        user.setLastLogin(LocalDateTime.now());

        userRepository.save(user);

        AuthResponse authResponse = new AuthResponse();

        authResponse.setJwt(token);
        authResponse.setTitle("Login success");
        authResponse.setMessage("Welcome Back " + user.getFullName());
        authResponse.setUserDTO(userMapper.toDTO(user));

        return authResponse;
    }

    private Authentication authenticate(String username, String password)
            throws UserException {

        UserDetails userDetails = customUserServiceImpl.loadUserByUsername(username);

        if (userDetails == null) {

            throw new UserException("user not found with given email " + username);
        }

        if (!passwordEncoder.matches(password, userDetails.getPassword())) {

            throw new UserException("password not match");
        }

        return new UsernamePasswordAuthenticationToken
                (username, null, userDetails.getAuthorities());
    }

    @Override
    public AuthResponse signup(UserDTO req) throws UserException {

        User user = userRepository.findByEmail(req.getEmail());

        if (user != null) {

            throw new UserException("email id already registered");
        }

        User createdUser = new User();

        createdUser.setEmail(req.getEmail());
        createdUser.setPassword(passwordEncoder.encode(req.getPassword()));
        createdUser.setPhone(req.getPhone());
        createdUser.setFullName(req.getFullName());
        createdUser.setLastLogin(LocalDateTime.now());
        createdUser.setRole(UserRole.ROLE_USER);
        createdUser.setProfileImage(req.getProfileImage());

        System.out.println("user role: " + createdUser.getRole());

        User savedUser = userRepository.save(createdUser);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                savedUser.getEmail(), savedUser.getPassword()
        );

        SecurityContextHolder.getContext().setAuthentication(auth);

        String jwt = jwtProvider.generateToken(auth);

        AuthResponse authResponse = new AuthResponse();

        authResponse.setJwt(jwt);
        authResponse.setTitle("register success");
        authResponse.setMessage("Welcome " + createdUser.getFullName());
        authResponse.setUserDTO(userMapper.toDTO(savedUser));

        return authResponse;
    }

    @Transactional
    public void createPasswordResetToken(String email) throws UserException {

        User user = userRepository.findByEmail(email);

        if (user == null) {

            throw new UserException("user not found with given email");
        }

        String frontendUrl = "http://localhost:5173/";

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expireDate(LocalDateTime.now().plusMinutes(5))
                .build();

        passwordResetTokenRepository.save(resetToken);

        String resetLink = frontendUrl + token;

        String subject = "Password Reset Request";

        String body = "You requested to reset your password." +
                " User this link (valid 5 minutes): " + resetLink;

        emailService.sendEmail(user.getEmail(), subject, body);

    }

    @Transactional
    public void resetPassword(String token, String newPassword) throws Exception {

        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByToken(token)
                .orElseThrow(
                        () -> new Exception("token not valid!")
                );

        if (resetToken.isExpired()) {
            passwordResetTokenRepository.delete(resetToken);
            throw new Exception("token expired");
        }

        User user = resetToken.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        passwordResetTokenRepository.delete(resetToken);
    }
}
