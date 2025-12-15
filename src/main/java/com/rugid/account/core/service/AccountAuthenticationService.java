package com.rugid.account.core.service;

import com.rugid.account.core.adapter.AccountPersistenceAdapter;
import com.rugid.account.core.dto.JwtAuthenticationResponse;
import com.rugid.account.core.dto.SignInRequest;
import com.rugid.account.core.entity.Account;
import com.rugid.account.core.entity.AccountDetails;
import com.rugid.account.core.entity.Authority;
import com.rugid.account.core.entity.Status;
import com.rugid.account.core.security.service.JwtService;
import com.rugid.account.dto.input.AuthDetails;
import com.rugid.account.exception.RegistrationException;
import com.rugid.account.port.input.CreateAccountUseCase;
import com.rugid.account.port.output.AccountOutputManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AccountAuthenticationService implements CreateAccountUseCase {

    private final AccountPersistenceAdapter accountPersistenceAdapter;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AccountEventPublisher accountEventPublisher;

    @Override
    @Transactional
    public void createAccount(AuthDetails authDetails) {
        if (!accountPersistenceAdapter.exist(authDetails.id())) {
            Account account = Account.builder()
                    .id(authDetails.id())
                    .name(authDetails.name())
                    .surname(authDetails.surname())
                    .email(authDetails.email())
                    .password(passwordEncoder.encode(authDetails.password()))
                    .about(authDetails.about())
                    .dateOfBirth(authDetails.dateOfBirth())
                    .phoneNumber(authDetails.phoneNumber())
                    .profilePicture(authDetails.profilePicture())
                    .status(Status.ENABLED)
                    .authority(Authority.valueOf(authDetails.role())).build();
            accountPersistenceAdapter.save(account);

            // Отправляем событие о создании
            accountEventPublisher.publishAccountCreated(account);
        } else {
            throw new RegistrationException("account with this id " + authDetails.id() + " already exists");
        }
    }


    public JwtAuthenticationResponse signIn(SignInRequest signInRequest)
    {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(signInRequest.getPhoneNumber(),signInRequest.getPassword()));

        var account = accountPersistenceAdapter.getByPhoneNumber(signInRequest.getPhoneNumber());

        AccountDetails accountDetails = new AccountDetails(account);

        var jwt = jwtService.generateToken(accountDetails);


        return new JwtAuthenticationResponse(jwt);
    }
}
