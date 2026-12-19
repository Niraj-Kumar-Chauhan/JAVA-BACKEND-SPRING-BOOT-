package in.nirajarmy.LibraryManagementSystem.mapper;

import in.nirajarmy.LibraryManagementSystem.model.User;
import in.nirajarmy.LibraryManagementSystem.payload.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
public class UserMapper {

    public  UserDTO toDTO (User user) {

        UserDTO userDTO = new UserDTO();

        userDTO.setEmail(user.getEmail());
        userDTO.setId(user.getId());
        userDTO.setFullName(user.getFullName());
        userDTO.setPhone(user.getPhone());
        userDTO.setLastLogin(user.getLastLogin());
        userDTO.setRole(user.getRole());

        return userDTO;
    }

    public  List<UserDTO>  userDTOList (List<User> users) {

        return users
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Set<UserDTO> userDTOSet (Set<User> userSet) {

        return userSet
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toSet());
    }

    public User toEntity (UserDTO userDTO) {

        User user = new User();

        user.setEmail(userDTO.getEmail());
        user.setFullName(userDTO.getFullName());
        user.setPhone(userDTO.getPhone());
        user.setPassword(userDTO.getPassword());
        user.setCreatedAt(userDTO.getLastLogin());
        user.setRole(userDTO.getRole());

        return user;
    }
}
