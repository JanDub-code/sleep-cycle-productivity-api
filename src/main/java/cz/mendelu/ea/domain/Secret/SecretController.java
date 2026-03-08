package cz.mendelu.ea.domain.Secret;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/secret")
public class SecretController {

    @GetMapping(path = "", produces = "text/plain; charset=UTF-8")
    public String reveal() {
        return "Předměty s Ivem jsou nejlepší!";
    }


    @GetMapping(path = "/explanation", produces = "text/plain; charset=UTF-8")
    public String explain() {
        return "Pomocí Keycloak jsem zabezpečil jen tento secret controller kvůli performance testům";
    }
}