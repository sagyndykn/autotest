package kz.janapost.authservice.security;

import kz.janapost.authservice.domain.User;
import kz.janapost.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates a single default operator account on first startup, if none exists yet.
 * There's no sign-up flow — this platform has one operator account for now.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.seed.jpid}")
    private String seedJpid;

    @Value("${admin.seed.password}")
    private String seedPassword;

    @Override
    public void run(String... args) {
        if (userRepository.findByJpid(seedJpid).isPresent()) {
            return;
        }
        User admin = new User();
        admin.setJpid(seedJpid);
        admin.setPasswordHash(passwordEncoder.encode(seedPassword));
        userRepository.save(admin);
        log.info("Seeded default operator account '{}'", seedJpid);
    }
}
