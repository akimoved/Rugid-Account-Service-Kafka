package com.rugid.account.core.service;

import com.rugid.account.core.adapter.AccountPersistenceAdapter;
import com.rugid.account.core.adapter.GRPCAdapter;
import com.rugid.account.core.entity.Account;
import com.rugid.account.dto.input.AuthDetails;
import com.rugid.account.dto.output.AccountResponse;
import com.rugid.account.exception.EntityNotFoundException;
import com.rugid.account.exception.EntitySimilarDataException;
import com.rugid.account.port.input.ChangeAccountInfoUseCase;
import com.rugid.account.port.input.DeleteAccountEntityUseCase;
import com.rugid.account.port.input.GetAccountInfoEntityUseCase;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.security.auth.login.AccountNotFoundException;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService implements GetAccountInfoEntityUseCase, ChangeAccountInfoUseCase, DeleteAccountEntityUseCase {

    private final AccountPersistenceAdapter accountPersistenceAdapter;
    private final GRPCAdapter grpcAdapter;
    private final AccountEventPublisher accountEventPublisher;

    @Override
    @Transactional
    public void changeName(Long userId, String name) {
        final Account account = getById(userId);
        if(account.getName().equals(name))
        {
            throw new EntitySimilarDataException("Account with name "+name+" already exists");
        }
        account.setName(name);
        accountPersistenceAdapter.save(account);
    }

    @Override
    @Transactional
    public void changeSurname(Long userId, String surname) {
        final Account account = accountPersistenceAdapter.getById(userId);
        if(account.getSurname().equals(surname))
        {
            throw new EntitySimilarDataException("Account with surname "+surname+" already exists");
        }
        account.setSurname(surname);
        accountPersistenceAdapter.save(account);
    }


    @Override
    @Transactional
    public void changeEmail(Long userId, String email) {
        final Account account = accountPersistenceAdapter.getById(userId);
        account.setEmail(email);
        accountPersistenceAdapter.save(account);
    }

    @Override
    @Transactional
    public void changeAbout(Long userId, String about) {
        final Account account = accountPersistenceAdapter.getById(userId);
        account.setAbout(about);
        accountPersistenceAdapter.save(account);
    }

    @Transactional
    public void changeBasicInfo(Long userId,AuthDetails dto) {
        Account account = accountPersistenceAdapter.getById(userId);

        if (!account.getPhoneNumber().equals(dto.phoneNumber())) {
            account.setPhoneNumber(dto.phoneNumber());
        }
        else {
            throw new EntitySimilarDataException("Account with phoneNumber "+dto.phoneNumber()+" already exists");
        }

        if (!account.getStatus().equals(dto.status())) {
            account.setStatus(dto.status());
        }
        else {
            throw new EntitySimilarDataException("Account with status "+dto.status()+" is already set");
        }

        if (!account.getEmail().equals(dto.email())) {
            account.setEmail(dto.email());
        }
        else {
            throw new EntitySimilarDataException("Account with email "+dto.email()+" already exists");
        }

        if (!account.getName().equals(dto.name())) {
            account.setName(dto.name());
        }
        else {
            throw new EntitySimilarDataException("Account with name "+dto.name()+" already exists");
        }

        if (!account.getSurname().equals(dto.surname())) {
            account.setSurname(dto.surname());
        }
        else {
            throw new EntitySimilarDataException("Account with surname "+dto.surname()+" already exists");
        }

        accountPersistenceAdapter.save(account);

        // Отправляем событие об обновлении
        accountEventPublisher.publishAccountUpdated(account);
    }



    @Override
    public void changeProfilePicture(Long userId, URL picture) {
        Account account = getById(userId);
        if (account.getProfilePicture() != null && !account.getProfilePicture().sameFile(picture)) {
            grpcAdapter.sendDeletePictureMessage(account.getProfilePicture());
        }
        if(Objects.requireNonNull(account.getProfilePicture()).sameFile(picture))
        {
            throw new EntitySimilarDataException("Account with picture with url "+picture+" already exists");
        }
        account.setProfilePicture(picture);
        accountPersistenceAdapter.save(account);
    }

    @Override
    @Transactional
    public void changeDateOfBirth(Long id, String dateOfBirthAsString) {
        final Account account = accountPersistenceAdapter.getById(id);
        final Date dateOfBirth;
        try {
            dateOfBirth = new SimpleDateFormat("yyyy-MM-dd").parse(dateOfBirthAsString);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Date must be of format yyyy-MM-dd");
        }
        if (Instant.now().isBefore(dateOfBirth.toInstant())) {
            throw new IllegalArgumentException("Date must point time in the past");
        }
        if(account.getDateOfBirth().equals(dateOfBirth))
        {
            throw new EntitySimilarDataException("Account with with birthday date "+dateOfBirth+" already exists");
        }
        account.setDateOfBirth(dateOfBirth);
        accountPersistenceAdapter.save(account);
    }

    @Override
    public Account getById(Long id) {
        return accountPersistenceAdapter.getById(id);
    }

    @Override
    public List<AccountResponse> getAll() {
        return accountPersistenceAdapter.getAll().stream().map(AccountResponse::create).toList();
    }

    @Override
    public List<AccountResponse> getAllByIds(List<Long> ids) {
        return accountPersistenceAdapter.getAllByIds(ids).stream().map(AccountResponse::create).toList();
    }

    @Override
    public Account getByPhoneNumber(String phoneNumber) {
        Account account =  accountPersistenceAdapter.getByPhoneNumber(phoneNumber);
        if(account==null)
        {
            throw new EntityNotFoundException("Account with phoneNumber "+phoneNumber+" not found");
        }
        return account;
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        // Сначала отправляем событие об удалении
        accountEventPublisher.publishAccountDeleted(id);

        accountPersistenceAdapter.delete(id);
    }

    @Override
    public void deleteAll() {
          accountPersistenceAdapter.deleteAll();
    }


}


