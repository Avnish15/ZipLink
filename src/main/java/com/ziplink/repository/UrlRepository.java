package com.ziplink.repository;

import com.ziplink.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UrlRepository extends JpaRepository<Url, Long> {

    Optional<Url> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    @Modifying
    @Query("update Url u set u.clickCount = u.clickCount + 1 where u.shortCode = :shortCode")
    void incrementClickCount(@Param("shortCode") String shortCode);
}
