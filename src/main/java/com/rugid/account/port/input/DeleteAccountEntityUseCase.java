package com.rugid.account.port.input;

public interface DeleteAccountEntityUseCase {
    void deleteById(Long id);
    void deleteAll();
}
