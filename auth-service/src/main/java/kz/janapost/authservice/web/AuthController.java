package kz.janapost.authservice.web;

import kz.janapost.authservice.repository.UserRepository;
import kz.janapost.authservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The one thing this service does: check a jpid/password pair and hand back a
 * token. Nothing else — anything that needs to know who's calling verifies that
 * token itself using the same shared secret, rather than asking this service again.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return userRepository.findByJpid(request.getJpid())
                .filter(user -> passwordEncoder.matches(request.getPassword(), user.getPasswordHash()))
                .map(user -> ResponseEntity.ok(
                        new LoginResponse(jwtService.issueToken(user.getJpid()), user.getJpid())))
                .orElseGet(() -> ResponseEntity.status(401).build());
    }
}
