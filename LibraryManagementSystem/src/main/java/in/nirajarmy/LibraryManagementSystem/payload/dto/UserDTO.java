package in.nirajarmy.LibraryManagementSystem.payload.dto;

import in.nirajarmy.LibraryManagementSystem.domain.UserRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;

    @NotNull(message = "email is required")
    private String email;

    @NotNull(message = "password is required")
    private String password;

    private String phone;

    private String profileImage;

    @NotNull(message = "fullName is required")
    private String fullName;

    private UserRole role;

    private String username;

    private LocalDateTime lastLogin;
}
