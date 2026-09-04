package kz.janapost.scenariorunner.service.auth;

import kz.janapost.scenariorunner.security.LoginRequest;
import kz.janapost.scenariorunner.security.LoginResponse;

/**
 * This service never checks a password itself — it hands the login attempt to
 * auth-service and relays back whatever that service decides.
 */
public interface AuthService {

    LoginResponse login(LoginRequest request);
}
