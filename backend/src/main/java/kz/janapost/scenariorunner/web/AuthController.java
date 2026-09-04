package kz.janapost.scenariorunner.web;

import kz.janapost.scenariorunner.security.LoginRequest;
import kz.janapost.scenariorunner.security.LoginResponse;
import kz.janapost.scenariorunner.service.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return response != null ? ResponseEntity.ok(response) : ResponseEntity.status(401).build();
    }
}
