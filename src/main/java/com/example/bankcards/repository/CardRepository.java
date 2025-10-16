package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByUser(User user);

    @Query("SELECT c FROM Card c WHERE " +
            "(:userId IS NULL OR c.user.id = :userId) AND " +
            "(:validBefore IS NULL OR c.validityPeriod <= :validBefore) AND " +
            "(:status IS NULL OR c.status = :status)")
    Page<Card> findBySearchParams(@Param("userId") Long userId,
                                  @Param("validBefore") Date validBefore,
                                  @Param("status") String status,
                                  Pageable pageable);
}