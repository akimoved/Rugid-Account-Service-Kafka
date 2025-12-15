package com.rugid.account.core.controller.input;


import com.rugid.account.core.entity.AccountDetails;
import org.springframework.lang.Nullable;

public class PrincipalProcessor {
    static Long getId(@Nullable Object principal) {

        if (principal instanceof AccountDetails accountDetails) {
            return accountDetails.getId();
        }
        return null;
    }
}
