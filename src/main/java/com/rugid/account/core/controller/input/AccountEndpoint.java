package com.rugid.account.core.controller.input;

import com.rugid.account.core.entity.Account;
import com.rugid.account.core.service.AccountService;
import com.rugid.account.dto.input.AuthDetails;
import com.rugid.account.dto.output.AccountResponse;
import com.rugid.account.validation.Patterns;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.MimeTypeUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URL;
import java.util.List;

import static com.rugid.account.core.controller.input.PrincipalProcessor.getId;

@RestController
@RequestMapping(value = "/api/v1/auth/login", produces = MimeTypeUtils.APPLICATION_JSON_VALUE)
@Transactional
@Validated
@RequiredArgsConstructor
public class AccountEndpoint {

    private final AccountService accountService;


    @PatchMapping("/name")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE_MODIFY_BASIC')")
    public void changeName(
            @RequestParam(name = "name") @Size(max = 50, min = 1) @Pattern(regexp = Patterns.USERNAME) String name,
            @AuthenticationPrincipal Object principal) {
        accountService.changeName(getId(principal), name);
    }

    @PatchMapping("/surname")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE_MODIFY_BASIC')")
    public void changeSurname(
            @RequestParam(name = "surname") @Size(max = 50, min = 1) @Pattern(regexp = Patterns.USERNAME) String surname,
            @AuthenticationPrincipal Object principal) {
        accountService.changeSurname(getId(principal), surname);
    }

    @GetMapping("/my-account")
    public AccountResponse getAccount(@AuthenticationPrincipal Object principal) {
        return AccountResponse.create(accountService.getById(getId(principal)));
    }

    @PatchMapping(path = "/avatar")
    public void changeProfilePicture(
            @RequestParam(name = "url") URL picture,
            @AuthenticationPrincipal Object principal) {
        accountService.changeProfilePicture(
                getId(principal), picture);
    }

    @PatchMapping("/email")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE_MODIFY_BASIC')")
    public void changeEmail(
            @RequestParam @Pattern(regexp = Patterns.EMAIL) String email,
            @AuthenticationPrincipal Object principal) {
        accountService.changeEmail(getId(principal), email);
    }

    @PatchMapping("/birth")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE_MODIFY_BASIC')")
    public void changeDateOfBirth(
            @RequestParam("dateOfBirth") String dateOfBirthAsString,
            @AuthenticationPrincipal Object principal) {
        accountService.changeDateOfBirth(getId(principal), dateOfBirthAsString);
    }

    @PatchMapping("/change-basic-info")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE_MODIFY_BASIC')")
    public void changeBasicInfo(@RequestBody AuthDetails basicInfo, @AuthenticationPrincipal Object principal) {
        accountService.changeBasicInfo(getId(principal), basicInfo);
    }

    @GetMapping("/get-accounts")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE_MODIFY_BASIC')")
    public ResponseEntity<List<AccountResponse>> getAccounts() {
        return new ResponseEntity<>(accountService.getAll(),HttpStatus.OK);
    }

    @GetMapping("/get-accounts-by-ids")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE_MODIFY_BASIC')")
    public ResponseEntity<List<AccountResponse>> getAccountsByIds(@RequestParam("ids") List<Long> accountIds) {
        return new ResponseEntity<>(accountService.getAllByIds(accountIds),HttpStatus.OK);
    }

    @GetMapping("/get-byPhoneNumber")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE_MODIFY_BASIC')")
    public Account getByPhoneNumber(@RequestParam("phone_number") String phoneNumber) {
       return accountService.getByPhoneNumber(phoneNumber);
    }

    @DeleteMapping("/deleteById")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE_MODIFY_BASIC')")
    public void deleteById(@RequestParam("id") Long id) {
        accountService.deleteById(id);
    }

    @DeleteMapping("/deleteAll")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE_MODIFY_BASIC')")
    public ResponseEntity<Void> deleteAll() {
        accountService.deleteAll();
        return new ResponseEntity<>(HttpStatus.OK);
    }




}

