package kz.janapost.scenariorunner.service.auth;

import kz.janapost.scenariorunner.security.LoginRequest;
import kz.janapost.scenariorunner.security.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
