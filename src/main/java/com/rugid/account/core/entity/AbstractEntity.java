package com.rugid.account.core.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.Hibernate;
import org.hibernate.annotations.BatchSize;
import org.springframework.lang.Nullable;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@MappedSuperclass
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@BatchSize(size = 20)

public abstract class AbstractEntity<IDType extends Serializable> {

    @Version
    @Builder.Default
    @Column(name = "optlock")
    @Getter
    protected Long version = 0L;


    @Temporal(TemporalType.TIMESTAMP)
    protected Date createdAt, updatedAt;

    @PreUpdate
    @PrePersist
    public void updateTimeStamps() {
        updatedAt = new Date();
        if (createdAt == null) {
            createdAt = updatedAt;
        }
    }

    public abstract @Nullable IDType getId();

    public Date getCreatedAt() {
        return this.createdAt;
    }

    public Date getUpdatedAt() {
        return this.updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        AbstractEntity<?> that = (AbstractEntity<?>) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}