package in.nirajarmy.OauthDemo_day_30.controller;

import in.nirajarmy.OauthDemo_day_30.dto.LoginUserRequestDto;
import in.nirajarmy.OauthDemo_day_30.dto.LoginUserResponseDto;
import in.nirajarmy.OauthDemo_day_30.dto.RegisterUserRequestDto;
import in.nirajarmy.OauthDemo_day_30.dto.RegisterUserResponseDto;
import in.nirajarmy.OauthDemo_day_30.service.JwtService;
import in.nirajarmy.OauthDemo_day_30.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class AuthController {

    private UserService userService;


    private JwtService jwtService;

    private AuthenticationManager authenticationManager;

    public AuthController
            (
                    UserService userService,
                    JwtService jwtService,
                    AuthenticationManager authenticationManager
            ) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }


    @PostMapping("/register")
    public ResponseEntity<RegisterUserResponseDto> register
            (
                    @RequestBody RegisterUserRequestDto requestDto
            ) {
        System.out.println("In AuthController register...");
        RegisterUserResponseDto responseDto
                = userService.httpRegister(requestDto);

        return ResponseEntity.ok(responseDto);
    }


    @PostMapping("/login")
    public LoginUserResponseDto login
            (
                    @RequestBody LoginUserRequestDto loginRequestDto
            ) {

        System.out.println("name: " + loginRequestDto.getEmail());

        Authentication authenticationRequest =
                UsernamePasswordAuthenticationToken.unauthenticated
                        (
                                loginRequestDto.getEmail(),
                                loginRequestDto.getPassword()
                        );
        System.out.println("Hii, In Login..." + authenticationRequest.getName());

        Authentication authentication =
                authenticationManager.authenticate(authenticationRequest);


        String token = jwtService.generateToken(authentication);

        return new LoginUserResponseDto(token);
    }
}
