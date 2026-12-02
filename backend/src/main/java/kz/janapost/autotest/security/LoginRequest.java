package kz.janapost.autotest.security;

import lombok.Data;

@Data
public class LoginRequest {
    private String jpid;
    private String password;
}
