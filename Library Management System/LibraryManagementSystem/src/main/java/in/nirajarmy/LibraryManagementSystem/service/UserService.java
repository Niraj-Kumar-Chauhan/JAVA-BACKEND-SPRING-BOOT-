package in.nirajarmy.LibraryManagementSystem.service;

import in.nirajarmy.LibraryManagementSystem.exception.UserException;
import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.UserDTO;

import java.util.List;

public interface UserService {

    User getCurrentUser () throws UserException;

    List<UserDTO> getAllUser ();

    User findById (Long userId) throws Exception;
}
