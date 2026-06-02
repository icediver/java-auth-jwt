package ru.coffeecoder.auth.controller.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String login;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
}
