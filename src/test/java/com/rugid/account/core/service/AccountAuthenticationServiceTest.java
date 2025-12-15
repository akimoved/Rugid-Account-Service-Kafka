package com.rugid.account.core.service;

import com.rugid.account.core.adapter.GRPCAdapter;
import com.rugid.account.core.dto.JwtAuthenticationResponse;
import com.rugid.account.core.dto.SignInRequest;
import com.rugid.account.core.entity.Account;
import com.rugid.account.core.entity.AccountDetails;
import com.rugid.account.core.entity.Authority;
import com.rugid.account.core.entity.Status;
import com.rugid.account.core.repository.AccountRepository;
import com.rugid.account.core.security.config.SecurityConfiguration;
import com.rugid.account.core.security.service.JwtService;
import com.rugid.account.dto.input.AuthDetails;
import com.rugid.account.exception.EntitySimilarDataException;
import com.rugid.account.exception.RegistrationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;


@SpringBootTest
@Import(SecurityConfiguration.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@AutoConfigureMockMvc
@Transactional
@Testcontainers
class AccountAuthenticationServiceTest {


    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:12.3"));

    @Test
    void connectionEstablished() {
        assertThat(postgres.isCreated()).isTrue();
        assertThat(postgres.isRunning()).isTrue();
    }

    private Account account;

    @BeforeEach
    public void setupInserts() throws MalformedURLException {
        account = Account.builder()
                .id(1L)
                .email("AMIRA@example.com")
                .name("DON")
                .surname("NASHER")
                .phoneNumber("9500296488")
                .about("I do programming")
                .profilePicture(new URL("https://images.unsplash.com/photo-1704340142770-b52988e5b6eb?q=80&w=1400&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDF8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D"))
                .password(passwordEncoder.encode("123"))
                .dateOfBirth(new Date(1993, 10, 15))
                .status(Status.ENABLED)
                .authority(Authority.valueOf(Authority.SCOPE_PROFILE_MODIFY_BASIC.name()))
                .build();
    }

    @Autowired
    private AccountAuthenticationService accountAuthenticationService;


    @Autowired
    private AccountService accountService;

    @Autowired
    private AuthenticationManager authenticationManager;


    @Autowired
    private JwtService jwtService;

    @MockBean
    private AccountRepository accountRepository;

    @MockBean
    private GRPCAdapter grpcAdapter;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("Testing CreateAccount without exception")
    void WhenCreateAccountDontThrowExceptionIfIdisUnique() throws MalformedURLException {
        AuthDetails authDetails = new AuthDetails(1L,
                "9500296488", "dan@gmail.com", passwordEncoder.encode("123"),
                "dan", "hizam", "I do programming",
                new URL("https://images.unsplash.com/photo-1704340142770-b52988e5b6eb?q=80&w=1400&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDF8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D"),
                Status.ENABLED, new Date(1993, 10, 15), Authority.SCOPE_PROFILE_MODIFY_BASIC.name());
        when(accountRepository.existsById(authDetails.id())).thenReturn(false);
        assertDoesNotThrow(
                () -> accountAuthenticationService.createAccount(authDetails));

    }


    @Test
    @DisplayName("Testing CreateAccount with exception")
    void CreateAccountThrowsExceptionIfIdiIsSimilar() throws MalformedURLException {
        AuthDetails authDetails = new AuthDetails(1L,
                "9500296488", "dan@gmail.com", passwordEncoder.encode("123"),
                "AMIRA", "hizam", "I do programming",
                new URL("https://images.unsplash.com/photo-1704340142770-b52988e5b6eb?q=80&w=1400&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDF8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D"),
                Status.ENABLED, new Date(1993, 10, 15), Authority.SCOPE_PROFILE_MODIFY_BASIC.name());
        when(accountRepository.existsById(authDetails.id())).thenReturn(true);
        assertThrows(RegistrationException.class, () -> accountAuthenticationService.createAccount(authDetails));

    }


    @Test
    @DisplayName("Testing signInReturnsToken without exception")
    void signInReturnsTokenIfSuccessful() {
        SignInRequest signInRequest = new SignInRequest();
        signInRequest.setPhoneNumber("9500296488");
        signInRequest.setPassword("123");
        when(accountRepository.findByPhoneNumber(signInRequest.getPhoneNumber())).thenReturn(Optional.of(account));
        AccountDetails accountDetails = new AccountDetails(account);
        var jwt = jwtService.generateToken(accountDetails);
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(signInRequest.getPhoneNumber(), signInRequest.getPassword()));
        JwtAuthenticationResponse authenticateResponseDto = accountAuthenticationService.signIn(signInRequest);
        assertThat(authenticateResponseDto).isNotNull();
        assertThat(jwt).isNotNull();

    }

    @Test
    @DisplayName("Testing changeName without exception")
    void changeNameWithoutExceptionIfNameIsUnique()  {
        when(accountRepository.save(account)).thenReturn(account);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertDoesNotThrow(() -> accountService.changeName(1L, "sarah"));
    }

    @Test
    @DisplayName("Testing changeName with exception")
    void changeNameThrowsExceptionIfNameIsSimilar() {
        when(accountRepository.save(account)).thenReturn(account);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertThrows(EntitySimilarDataException.class, () -> accountService.changeName(1L, "DON"));
    }

    @Test
    @DisplayName("Testing changeSurname with exception")
    void changeSurnameThrowsExceptionIfSurnameIsSimilar() {
        when(accountRepository.save(account)).thenReturn(account);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertThrows(EntitySimilarDataException.class, () -> accountService.changeSurname(1L, "NASHER"));
    }

    @Test
    @DisplayName("Testing changeSurname without exception")
    void changeSurnameWithoutExceptionIfSurnameIsUnique() {
        when(accountRepository.save(account)).thenReturn(account);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertDoesNotThrow(() -> accountService.changeSurname(1L, "HIZAM"));
    }

    @Test
    @DisplayName("Testing changeEmail without exception")
    void changeEmailWithoutException(){
        when(accountRepository.save(account)).thenReturn(account);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertDoesNotThrow(() -> accountService.changeEmail(1L, "AMIRA@example.com"));
    }


    @Test
    @DisplayName("Testing changeAbout without exception")
    void changeAboutWithoutException() throws MalformedURLException {
        when(accountRepository.save(account)).thenReturn(account);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertDoesNotThrow(() -> accountService.changeAbout(1L, "I do programming"));
    }

    @Test
    @DisplayName("Testing changeBasicInfo with exception")
    void changeBasicInfoThrowsExceptionIfOneOfTheDataIsSimilar() throws MalformedURLException {
        AuthDetails authDetails = new AuthDetails(1L,
                "9500296588", "dan@gmail.com", passwordEncoder.encode("123"),
                "AMIRA", "hizam", "I do programming",
                new URL("https://images.unsplash.com/photo-1704340142770-b52988e5b6eb?q=80&w=1400&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDF8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D"),
                Status.ENABLED, new Date(1993, 10, 15), Authority.SCOPE_PROFILE_MODIFY_BASIC.name());
        when(accountRepository.save(account)).thenReturn(account);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertThrows(EntitySimilarDataException.class, () -> accountService.changeBasicInfo(1L, authDetails));
    }

    @Test
    @DisplayName("Testing changeBasicInfo without exception")
    void changeBasicWithoutExceptionIfAllDataAreUnique() throws MalformedURLException {
        Account account2 = Account.builder()
                .id(1L)
                .email("AMIRA@example.com")
                .name("DON")
                .surname("NASHER")
                .phoneNumber("9500296558")
                .about("I do programming")
                .profilePicture(new URL("https://images.unsplash.com/photo-1704340142770-b52988e5b6eb?q=80&w=1400&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDF8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D"))
                .password(passwordEncoder.encode("123"))
                .dateOfBirth(new Date(1993, 10, 15))
                .status(Status.DISABLED)
                .authority(Authority.valueOf(Authority.SCOPE_PROFILE_MODIFY_BASIC.name()))
                .build();
        AuthDetails authDetails = new AuthDetails(1L,
                "9500296588", "dan@gmail.com", passwordEncoder.encode("123"),
                "AMIRA", "hizam", "I do programming",
                new URL("https://images.unsplash.com/photo-1704340142770-b52988e5b6eb?q=80&w=1400&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDF8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D"),
                Status.ENABLED, new Date(1993, 10, 15), Authority.SCOPE_PROFILE_MODIFY_BASIC.name());
        when(accountRepository.save(account2)).thenReturn(account2);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account2));
        assertDoesNotThrow(() -> accountService.changeBasicInfo(1L, authDetails));
    }

    @Test
    @DisplayName("Testing changeProfilePicture without exception")
    public void changeProfilePictureWithoutIfPictureIsUnique() {
        when(accountRepository.save(account)).thenReturn(account);
        doNothing().when(grpcAdapter).sendDeletePictureMessage(account.getProfilePicture());
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertDoesNotThrow(() -> accountService.changeProfilePicture(1L, new URL("https://images.unsplash.com/photo-1704340142770-b52988e5b6eb?q=80&w=1400&autyo=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDF8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D")));
    }

    @Test
    @DisplayName("Testing changeProfilePicture with exception")
    public void changeProfilePictureThrowsExceptionIfPictureIsSimilar() {
        when(accountRepository.save(account)).thenReturn(account);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertThrows(EntitySimilarDataException.class, () -> accountService.changeProfilePicture(1L, new URL("https://images.unsplash.com/photo-1704340142770-b52988e5b6eb?q=80&w=1400&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDF8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D")));
    }

    @Test
    @DisplayName("Testing changeDateOfBirth with exception")
    void changeDateOfBirthThrowsExceptionIfDateFormatIsIncorrect() {
        when(accountRepository.save(account)).thenReturn(account);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertThrows(IllegalArgumentException.class,()->accountService.changeDateOfBirth(1L,"10201991"));
    }


    @Test
    @DisplayName("Testing changeDateOfBirth without exception")
    void changeDateOfBirthWithoutExceptionIfDateFormatIsCorrect() {
        when(accountRepository.save(account)).thenReturn(account);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        assertDoesNotThrow(()->accountService.changeDateOfBirth(1L,"1993-10-15"));
    }


    @Test
    @DisplayName("Testing deleteById without exception")
    void deleteByIdTest()  {
        doNothing().when(accountRepository).deleteById(1L);
        assertDoesNotThrow(()->accountService.deleteById(1L));
    }

    @Test
    @DisplayName("Testing deleteAll without exception")
    void deleteAllTest()  {
        doNothing().when(accountRepository).deleteAll();
        assertDoesNotThrow(()->accountService.deleteAll());
    }



}