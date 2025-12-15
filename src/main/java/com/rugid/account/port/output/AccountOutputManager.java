package com.rugid.account.port.output;

import com.rugid.account.core.entity.Account;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;



public interface AccountOutputManager {

    Account getById(Long userId);

    void save(Account account);

    List<Account> getAll();
    List<Account> getAllByIds(List<Long> ids);

    Account getByPhoneNumber(String phoneNumber);

    void delete(Long id);

    void deleteAll();

    boolean exist(Long id);

    Account getByEmail(String email);

    UserDetailsService userDetailsService();



}
