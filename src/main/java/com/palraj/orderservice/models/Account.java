package com.palraj.orderservice.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;


@Entity
@Table(name = "accounts")
@Getter
@NoArgsConstructor
public class Account extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    private BigDecimal balance;

    @Version /* Hibernate automatically maintains the version number whenever the entity is updated. */
    private Long version;

    public Account(BigDecimal balance) {
        this.balance = balance;
    }
}
