package in.nirajarmy.LibraryManagementSystem.payload.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {

    private String token;

    @NotNull(message = "password is required")
    private String newPassword;
}
