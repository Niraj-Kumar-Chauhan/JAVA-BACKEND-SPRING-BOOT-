package in.nirajarmy.OauthDemo_day_30.dto;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterUserRequestDto {

    private String username;

    private String provider;

    private String email;

    private String password;

}
