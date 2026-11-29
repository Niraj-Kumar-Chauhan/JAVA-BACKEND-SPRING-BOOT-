package in.nirajarmy.LibraryManagementSystem.service;


import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.payload.dto.UserDTO;
import in.nirajarmy.LibraryManagementSystem.payload.response.AuthResponse;

public interface AuthService {

    AuthResponse login (String username, String password) throws UserException;

    AuthResponse signup (UserDTO req) throws UserException;

    void createPasswordResetToken (String email) throws UserException;

    void resetPassword (String token, String newPassword) throws Exception;
}
