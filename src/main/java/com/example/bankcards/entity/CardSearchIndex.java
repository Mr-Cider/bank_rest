package com.example.bankcards.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "card_search_index")
@Getter
@Setter
@NoArgsConstructor
public class CardSearchIndex {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_id")
    private Long cardId;

    @Column(name = "number_hash", unique = true, nullable = false, length = 255)
    private String numberHash;

    public CardSearchIndex(Long cardId, String numberHash) {
        this.cardId = cardId;
        this.numberHash = numberHash;
    }
}