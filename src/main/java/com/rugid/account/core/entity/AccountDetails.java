package com.rugid.account.core.entity;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;



public record AccountDetails(Account account) implements UserDetails {


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(account.getAuthority().name()));
    }

    @Override
    public String getPassword() {
        return account.getPassword();
    }

    @Override
    public String getUsername() {
        return account.getPhoneNumber();
    }

    @Override
    public boolean isAccountNonExpired() {
        return account.getStatus().equals(Status.ENABLED);
    }

    @Override
    public boolean isAccountNonLocked() {
        return account.getStatus().equals(Status.ENABLED);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return account.getStatus().equals(Status.ENABLED);
    }

    public Long getId() {
        assert account.getId() != null;
        return account.getId();
    }

}
