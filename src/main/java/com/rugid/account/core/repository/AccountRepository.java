package com.rugid.account.core.repository;

import com.rugid.account.core.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long>,
        JpaSpecificationExecutor<Account> {
    Optional<Account> findByPhoneNumber(String phoneNumber);
    List<Account> findByIdIn(Collection<Long> ids);
    Optional<Account> findByEmail(String email);


}
