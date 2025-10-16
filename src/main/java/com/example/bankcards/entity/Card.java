package com.example.bankcards.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 255)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "validity_period", nullable = false)
    private Date validityPeriod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Status status;

    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal balance;

    @OneToMany(mappedBy = "fromCard", fetch = FetchType.LAZY)
    private List<Transfer> outgoingTransfers;

    @OneToMany(mappedBy = "toCard", fetch = FetchType.LAZY)
    private List<Transfer> incomingTransfers;

    public enum Status {
        ACTIVE, BLOCKED, EXPIRED
    }
}