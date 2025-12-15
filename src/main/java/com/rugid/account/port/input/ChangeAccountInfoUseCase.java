package com.rugid.account.port.input;

import com.rugid.account.core.entity.Account;
import com.rugid.account.core.entity.Status;

import java.io.InputStream;
import java.net.URL;
import java.util.Date;



public interface ChangeAccountInfoUseCase {
    void changeName(Long userId, String name);
    void changeSurname(Long userId, String surname);

    void changeEmail(Long userId, String email);

    void changeAbout(Long userId, String about);

    void changeProfilePicture(Long userId, URL imgUri);

    void changeDateOfBirth(Long id, String dateOfBirth);
}
