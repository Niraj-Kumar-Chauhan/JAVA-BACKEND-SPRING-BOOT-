package in.nirajarmy.LibraryManagementSystem.payload.response;

import in.nirajarmy.LibraryManagementSystem.payload.dto.UserDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String jwt;

    private String message;

    private String title;

    private UserDTO userDTO;
}
