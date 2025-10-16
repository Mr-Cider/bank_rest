package com.example.bankcards.repository;

import com.example.bankcards.entity.CardSearchIndex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CardSearchIndexRepository extends JpaRepository<CardSearchIndex, Long> {


    boolean existsByNumberHash(String numberHash);

    @Query("SELECT csi FROM CardSearchIndex csi JOIN Card c ON csi.cardId = c.id WHERE csi.numberHash = :numberHash AND c.user.id = :userId")
    Optional<CardSearchIndex> findByNumberHashAndUserId(@Param("numberHash") String numberHash,
                                                        @Param("userId") Long userId);
}