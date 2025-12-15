package com.rugid.account.dto.input;

import com.rugid.account.core.entity.Status;
import org.springframework.lang.Nullable;

import java.net.URL;
import java.util.Date;


public record AuthDetails(Long id, String phoneNumber, String email,String password, String name, String surname,  @Nullable
 String about, URL profilePicture, Status status, Date dateOfBirth,String role) {
}
