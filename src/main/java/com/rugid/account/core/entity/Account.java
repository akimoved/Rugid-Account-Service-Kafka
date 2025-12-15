package com.rugid.account.core.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.Hibernate;
import org.hibernate.annotations.BatchSize;
import org.springframework.lang.Nullable;

import java.net.URL;
import java.util.Date;
import java.util.Objects;

@Getter
@Setter

@NoArgsConstructor
@AllArgsConstructor
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Builder
@BatchSize(size = 20)
@Table(name = "accounts")
public class Account extends AbstractEntity<Long> {
    @Id
    private Long id;

    @Column(nullable = false, unique = true)
    protected String phoneNumber;

    @Column(nullable = false, unique = true)
    protected String name, surname;
    @Enumerated(EnumType.STRING)
    protected Status status;

    @Column(nullable = false, unique = true)
    protected String email;

    @Column(nullable = false, unique = true)
    private String password;

    @Column(nullable = false, unique = true)
    protected String about;

    @Nullable
    protected URL profilePicture;

    @Column(nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    protected Date dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Authority authority;

//    public Account(String phoneNumber, String name, String surname, Status status, @Nullable String email, @Nullable String about, @Nullable URL profilePicture, Date dateOfBirth, Long id) {
//        this.phoneNumber = phoneNumber;
//        this.name = name;
//        this.surname = surname;
//        this.status = status;
//        this.email = email;
//        this.about = about;
//        this.profilePicture = profilePicture;
//        this.dateOfBirth = dateOfBirth;
//        this.id = id;
//    }



//    public Account(Long id, String phoneNumber) {
//        this.id = id;
//        this.phoneNumber = phoneNumber;
//    }
//
//    public Account(String phoneNumber, String name, Status status) {
//        this.phoneNumber = phoneNumber;
//        this.name = name;
//        this.status = status;
//    }

//    public Account(String phoneNumber, Status status) {
//        this.phoneNumber = phoneNumber;
//        this.status = status;
//    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Account account = (Account) o;
        return getId() != null && Objects.equals(getId(), account.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}