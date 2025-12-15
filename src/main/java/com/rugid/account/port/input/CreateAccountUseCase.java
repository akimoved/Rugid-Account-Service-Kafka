package com.rugid.account.port.input;

import com.rugid.account.dto.input.AuthDetails;

public interface CreateAccountUseCase {
    void createAccount(AuthDetails authDetails);
}
