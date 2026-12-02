package kz.janapost.autotest.service.auth;

import kz.janapost.autotest.security.LoginRequest;
import kz.janapost.autotest.security.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
