package com.rugid.account.core.adapter;

import com.rugid.account.core.entity.Account;
import com.rugid.account.core.repository.AccountRepository;
import com.rugid.account.core.entity.AccountDetails;
import com.rugid.account.exception.EntityNotFoundException;
import com.rugid.account.port.output.AccountOutputManager;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class AccountPersistenceAdapter implements AccountOutputManager {

    private final AccountRepository accountRepository;



    @Override
    public Account getById(Long userId) {
        return accountRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }

    @Override
    public void save(Account account) {
        accountRepository.save(account);
    }

    @Override
    public List<Account> getAll() {
        return accountRepository.findAll();
    }

    @Override
    public List<Account> getAllByIds(List<Long> ids) {
        return accountRepository.findByIdIn(ids);
    }

    @Override
    public Account getByPhoneNumber(String phoneNumber) {
        return accountRepository.findByPhoneNumber(phoneNumber).orElseThrow(
                () -> new EntityNotFoundException(String.format(
                        "Account with phone number %s not found",
                        phoneNumber))
        );
    }

    @Override
    public void delete(Long id) {
        accountRepository.deleteById(id);
    }

    @Override
    public void deleteAll() {
        accountRepository.deleteAll();
    }

    @Override
    public boolean exist(Long id) {
        return accountRepository.existsById(id);
    }

    @Override
    public Account getByEmail(String email) {
            return accountRepository.findByEmail(email).orElseThrow(()-> new UsernameNotFoundException("User not found"));
    }

    @Override
    public UserDetailsService userDetailsService() {
           return phoneNumber -> {
              Account account = getByPhoneNumber(phoneNumber);
               return new AccountDetails(account);
        };
    }


}
