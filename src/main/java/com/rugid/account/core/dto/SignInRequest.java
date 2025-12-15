package com.rugid.account.core.dto;


import lombok.Data;

@Data
public class SignInRequest {
    private String phoneNumber;
    private String password;
}
