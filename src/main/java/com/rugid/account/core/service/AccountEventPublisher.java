package com.rugid.account.core.service;

import com.rugid.account.core.entity.Account;
import com.rugid.account.dto.output.AccountEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.account-sync}")
    private String accountSyncTopic;

    public void publishAccountCreated(Account account) {
        AccountEvent event = new AccountEvent(
                account.getId(),
                account.getPhoneNumber(),
                account.getStatus().name(),
                account.getEmail(),
                account.getName(),
                account.getSurname(),
                account.getDateOfBirth(),
                "CREATE"
        );
        kafkaTemplate.send(accountSyncTopic, String.valueOf(account.getId()), event);
        log.info("Sent CREATE event for account id: {}", account.getId());
    }

    public void publishAccountUpdated(Account account) {
        AccountEvent event = new AccountEvent(
                account.getId(),
                account.getPhoneNumber(),
                account.getStatus().name(),
                account.getEmail(),
                account.getName(),
                account.getSurname(),
                account.getDateOfBirth(),
                "UPDATE"
        );
        kafkaTemplate.send(accountSyncTopic, String.valueOf(account.getId()), event);
        log.info("Sent UPDATE event for account id: {}", account.getId());
    }

    public void publishAccountDeleted(Long accountId) {
        AccountEvent event = new AccountEvent(
                accountId,
                null,
                null,
                null,
                null,
                null,
                null,
                "DELETE"
        );
        kafkaTemplate.send(accountSyncTopic, String.valueOf(accountId), event);
        log.info("Sent DELETE event for account id: {}", accountId);
    }
}
