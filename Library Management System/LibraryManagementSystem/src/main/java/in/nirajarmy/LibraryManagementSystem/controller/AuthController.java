
package in.nirajarmy.LibraryManagementSystem.controller;


import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.UserDTO;
import in.nirajarmy.LibraryManagementSystem.payload.request.ForgotPasswordRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.LoginRequest;
import in.nirajarmy.LibraryManagementSystem.payload.request.ResetPasswordRequest;
import in.nirajarmy.LibraryManagementSystem.payload.response.ApiResponse;
import in.nirajarmy.LibraryManagementSystem.payload.response.AuthResponse;
import in.nirajarmy.LibraryManagementSystem.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signupHandler
            (@RequestBody @Valid UserDTO userDTO) throws UserException {

        AuthResponse response = authService.signup(userDTO);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginHandler
            (@RequestBody @Valid LoginRequest request) throws UserException {

        AuthResponse response =
                authService.login(request.getEmail(), request.getPassword());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword
            (@RequestBody ForgotPasswordRequest request) throws UserException {

        authService.createPasswordResetToken(request.getEmail());

        ApiResponse response = new ApiResponse(
                "A Reset link sent to your email", true
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword
            (@RequestBody ResetPasswordRequest request) throws Exception {

        authService.resetPassword(request.getToken(), request.getNewPassword());

        ApiResponse response = new ApiResponse(
                "password reset successfully", true
        );

        return ResponseEntity.ok(response);
    }
}
