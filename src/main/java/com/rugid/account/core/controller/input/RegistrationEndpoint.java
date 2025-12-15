package com.rugid.account.core.controller.input;

import com.rugid.account.core.dto.JwtAuthenticationResponse;
import com.rugid.account.core.dto.SignInRequest;
import com.rugid.account.core.service.AccountAuthenticationService;
import com.rugid.account.dto.input.AuthDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@CrossOrigin
public class RegistrationEndpoint {

    private final AccountAuthenticationService accountService;


    @PostMapping("/register-account")
    public void Register(@RequestBody @Valid AuthDetails authDetails) {
        accountService.createAccount(authDetails);
    }

    @PostMapping("/login")
    public JwtAuthenticationResponse signIn(@RequestBody SignInRequest signIn) {
        return accountService.signIn(signIn);
    }


}
