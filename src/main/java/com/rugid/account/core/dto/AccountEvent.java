package com.rugid.account.core.dto;

import java.util.Date;

public record AccountEvent(
        Long id,
        String phoneNumber,
        String status, // "ENABLED", "DISABLED", "BANNED"
        String email,
        String name,
        String surname,
        Date dateOfBirth,
        String action // "CREATE", "UPDATE", "DELETE"
) {}
