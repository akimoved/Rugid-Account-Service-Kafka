package com.rugid.account.port.input;

import com.rugid.account.core.entity.Account;
import com.rugid.account.dto.output.AccountResponse;

import java.util.List;

public interface GetAccountInfoEntityUseCase {
    Account getByPhoneNumber(String phoneNumber);
    Account getById(Long id);
    List<AccountResponse> getAllByIds(List<Long> ids);
    List<AccountResponse> getAll();
}
