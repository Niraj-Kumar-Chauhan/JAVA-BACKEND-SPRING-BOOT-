package in.nirajarmy.OauthDemo_day_30.controller;


import in.nirajarmy.OauthDemo_day_30.entity.User;
import in.nirajarmy.OauthDemo_day_30.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class UserController {

    private UserService userService;

    public UserController (UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String hello() {
        return """
                Public Home
                
                Login Using: localhost:8080/oauth2/authorization/google
                """;
    }

    @GetMapping("/say-hii")
    public String hii () {
        return "Hii, How are you...";
    }

    @GetMapping("/profile")
    public Map<String, Object> profile
            (@AuthenticationPrincipal OidcUser oidcUser) {
        User user = userService.findByProviderAndSubject
                ("google", oidcUser.getSubject()).orElseThrow();

        Map<String, Object> response = new HashMap<>();

        response.put(
                "internalUserId",
                user.getId()
        );

        response.put(
                "provider",
                user.getProvider()
        );

        response.put(
                "subject",
                oidcUser.getSubject()
        );

        response.put(
                "name",
                oidcUser.getClaimAsString("name")
        );

        response.put(
                "email",
                oidcUser.getClaimAsString("email")
        );

        return response;
    }
}
