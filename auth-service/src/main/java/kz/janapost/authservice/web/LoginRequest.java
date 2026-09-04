package kz.janapost.authservice.web;

import lombok.Data;

@Data
public class LoginRequest {
    private String jpid;
    private String password;
}
