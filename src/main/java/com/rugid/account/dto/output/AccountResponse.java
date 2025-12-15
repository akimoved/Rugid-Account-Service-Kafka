package com.rugid.account.dto.output;

import com.rugid.account.core.entity.Account;
import com.rugid.account.core.entity.Status;

import java.net.URL;
import java.util.Date;

public record AccountResponse(         Long id,
                                       String name,
                                       String surname,
                                       String phoneNumber,
                                       Status status,
                                       String email,
                                       String about,
                                       URL profilePicture,
                                       Date dateOfBirth) {
    public static AccountResponse create(Account account){
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getSurname(),
                account.getPhoneNumber(),
                account.getStatus(),
                account.getEmail(),
                account.getAbout(),
                account.getProfilePicture(),
                account.getDateOfBirth()
        );
    }
}
